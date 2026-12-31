# Mini-Moodle on AWS

[![Quality Gate Passed](https://sonarcloud.io/api/project_badges/measure?project=citizensalias_mini-moodle-aws_backend&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=citizensalias_mini-moodle-aws_backend)
![Infra](https://github.com/CitizensAlias/mini-moodle-aws/actions/workflows/infra.yml/badge.svg)
![Frontend](https://github.com/CitizensAlias/mini-moodle-aws/actions/workflows/frontend-build.yml/badge.svg)
![Backend](https://github.com/CitizensAlias/mini-moodle-aws/actions/workflows/backend-build.yml/badge.svg)
![Gitleaks](https://github.com/CitizensAlias/mini-moodle-aws/actions/workflows/gitleaks.yml/badge.svg)
![Mutation](https://github.com/CitizensAlias/mini-moodle-aws/actions/workflows/mutation.yml/badge.svg)
![Deploy](https://github.com/CitizensAlias/mini-moodle-aws/actions/workflows/deploy.yml/badge.svg)


## 1. Application and Problem Statement

A small web platform for distributing learning materials (text and images) to selected users.

**Problem:** an instructor wants to share materials with specific people only, without public links and without users having to register themselves on the platform.

**Main Features**

- One admin who is assigned from a secret upon first startup.
- The admin creates user accounts with a username (assigned by admin) and a one-time password.
- On first login the user should set their own password.
- The admin uploads materials (text posts and images) and selects which users may access which material.
- Users see only materials they were granted. Images are served through short-lived presigned S3 URLs, issued only after an authorization check.

## 2. Architecture

### 2.0 Glossary
* **ACM (AWS Certificate Manager)** - handles provisioning, management, and deployment of SSL/TLS certificates.
* **S3 (Simple Storage Service)** - provides scalable object storage for data, backups, and Terraform state files.
* **ECR (Elastic Container Registry)** - stores the Docker images of the frontend and backend.
* **ECS (Elastic Container Service)** - orchestrates and manages Docker containers.
* **ECS Fargate** - runs containers serverless without managing underlying EC2 instances.
* **R53 (Amazon Route 53)** - provides scalable DNS routing to translate domain names into IP addresses.
* **ALB (Application Load Balancer)** - distributes incoming HTTP/HTTPS traffic across multiple targets.
* **RDS (Relational Database Service)** - sets up, operates, and scales managed relational databases.
* **OAC (Origin Access Control)** - restricts access to an S3 bucket so only a specific CloudFront distribution can read its files.
* **IGW (Internet Gateway)** - connects the VPC to the internet.



### 2.1 Software architecture

```mermaid
flowchart LR
    U[Browser] -->|"HTTPS (static page)"| FE[Frontend<br/>Blazor SSR + MudBlazor]
    FE -->|"HTTP, localhost"| BE[Backend<br/>Spring Boot REST API]
    BE -->|JDBC| DB[(PostgreSQL<br/>users, materials, grants)]
    BE -->|upload / delete<br/>validated| FS[(Object storage<br/>image files)]
    U -->|GET via presigned URL| FS

    classDef frontend fill:#386641,color:#fff,stroke:#24422a,stroke-width:2px
    classDef backend fill:#2b4c7e,color:#fff,stroke:#1b3152,stroke-width:2px
    classDef database fill:#bc4749,color:#fff,stroke:#822e30,stroke-width:2px
    class FE frontend
    class BE,FS backend
    class DB database
```

| Component | Responsibility |
|---|---|
| Frontend | C# Blazor application: the UI is rendered on the server. Provides login, admin screens (users, materials, access) and the user material view. It is the only client of the backend, calls it over `localhost` and keeps the JWT on the server side, so the browser only holds a session cookie. |
| Backend | Authentication (BCrypt + JWT), authorization of every material access, upload validation (type, size), presigned URL generation. Not reachable from the internet, only from the frontend container. |
| PostgreSQL | Users, materials (metadata and text), access grants, S3 object keys. |
| Object storage | Image binaries. The bucket is fully private. The browser loads images directly from it via presigned URLs. |

### 2.2 AWS

```mermaid
flowchart TB
    User[Browser]

    subgraph AWS[AWS region us-east-1]
        ECR[ECR<br/>frontend + backend images]
        R53[Route 53, planned<br/>somedomain.de]
        ACM[ACM certificate, planned<br/>somedomain.de]
        S3IMG[(S3: uploads bucket<br/>private)]
        SM[Secrets Manager]
        CW[CloudWatch<br/>Logs, Alarm planned]

        subgraph VPC[VPC 10.0.0.0/16]
            IGW[Internet Gateway]
            subgraph PUB[Public load balancer subnets, 2 AZs]
                ALB[Application Load Balancer<br/>HTTPS :443, :80 redirects to HTTPS<br/>planned, currently HTTP :80<br/>SG: internet]
            end
            subgraph APP[Private application subnets, 2 AZs]
                subgraph TASK[2x ECS Fargate task, SG: :5000 from VPC only]
                    FE[Frontend container<br/>Blazor :5000]
                    BE[Backend container<br/>Spring Boot :8080<br/>localhost only]
                end
            end
            subgraph PRIV[Private database subnets, 2 AZs]
                RDS[(RDS PostgreSQL<br/>db.t3.micro, Multi-AZ)]
            end
        end
    end

    User -->|"HTTPS (planned, currently HTTP)"| IGW
    IGW --> ALB
    ALB -->|"HTTP :5000, inside VPC"| FE
    FE -->|"HTTP localhost:8080"| BE
    BE -->|:5432| RDS
    BE -->|AWS SDK, HTTPS| S3IMG
    User -->|HTTPS, presigned URL| S3IMG
    ECR -.->|image pull via IGW| TASK
    SM -.->|DB password, JWT secret,<br/>admin seed| BE
    FE -.->|logs| CW
    BE -.->|logs| CW
    ALB -.->|"5xx metric (planned)"| CW
    R53 -.->|alias<br/>somedomain.de| ALB
    ACM -.->|TLS certificate for<br/>somedomain.de| ALB

    classDef frontend fill:#386641,color:#fff,stroke:#24422a,stroke-width:2px
    classDef backend fill:#2b4c7e,color:#fff,stroke:#1b3152,stroke-width:2px
    classDef database fill:#bc4749,color:#fff,stroke:#822e30,stroke-width:2px
    classDef shared fill:#a66321,color:#fff,stroke:#6e4014,stroke-width:2px

    class FE frontend
    class BE,ECR,SM,S3IMG backend
    class RDS database
    class R53,ACM,CW,ALB,IGW shared
```

| AWS service | Used for |
|---|---|
| S3 (1 bucket) | Private storage for uploaded images<ul><li>Public access blocked, HTTPS only</li><li>Encryption at rest (AES-256)</li><li>Versioning active</li><li>Lifecycle: Glacier after 90 days, deletion after 365 days</li></ul> |
| Route 53 + ACM (planned) | Domain `somedomain.de` pointing to the ALB (alias record) and its free TLS certificate (DNS validation) |
| Application Load Balancer | HTTPS termination, HTTP to HTTPS redirect (both planned, currently HTTP :80), health checks, sticky sessions (cookie, 1 hour), entry point for the whole application |
| ECS Fargate | Runs two identical tasks, each with a frontend and a backend container |
| ECR (2 repositories) | Docker images of the frontend and backend, scanned on push, only the last 10 images are kept |
| RDS PostgreSQL | Relational data |
| Secrets Manager | JWT secret, initial admin password and database password (managed by RDS) |
| CloudWatch | Logs of both containers and the database (retention 7 days), alarm (planned) |

### 2.3 Network and security groups

| Subnets (one per AZ) | CIDR blocks | Internet route |
|---|---|---|
| Load balancer (public) | `10.0.1.0/24`, `10.0.2.0/24` | yes |
| Application (private) | `10.0.3.0/24`, `10.0.4.0/24` | outbound use only (image pulls, AWS services); tasks have a public IP for this |
| Database (private) | `10.0.5.0/24`, `10.0.6.0/24` | no |

| Name | Resource | Subnet | Inbound / Outbound |
|---|---|---|---|
| mini-moodle-aws-alb | ALB | public | Inbound 443 (planned) and 80 from the internet (80 will only redirect to HTTPS). All outbound. |
| ecs-task-from-and-to-load-balancer | ECS task | private | Inbound and outbound 5000 within the VPC. Backend port 8080 is not opened, it is reachable only via `localhost` inside the task. |
| outbound-http-security-group | ECS task | private | Outbound 443 to pull docker images and reach AWS services. |
| backend-to-database-security-group | ECS task | private | Outbound 5432 within the VPC. |
| database-from-backend--security-group | RDS | private | Inbound 5432 from the backend only. |

### 2.4 Key architectural decisions

| Decision | Reason | Trade-off |
|---|---|---|
| Blazor **Server** in Static Server rendering mode instead of WebAssembly | Frontend runs as a container next to the backend: no CloudFront, nor frontend S3 bucket. The browser never calls the backend, so no CORS and no JWT in the browser | No persistent SignalR connection thus no interactive UIs/feutures |
| Frontend and backend as two containers in one Fargate task, run twice | Backend is reachable only via `localhost`, so it is not exposed to the internet; no service discovery needed | Both are deployed and scaled together (one task definition, one pipeline) |
| Sticky sessions on the ALB | Each frontend container encrypts its login cookies with its own keys, so a user has to stay on the same task | Users have to log in again if their task fails or is replaced |
| ALB with ACM certificate and own domain (planned, currently HTTP) | HTTPS between browser and ALB; certificate is free and auto-renewed | Own domain and Route 53 zone needed; traffic ALB to task is HTTP inside the VPC |
| Fargate instead of EC2 | No OS or Docker to maintain; rolling updates and health checks via ECS | Higher cost than a single EC2 |
| ECS tasks in **private** subnets with an internet route for image pulls, port 5000 reachable only from inside the VPC | Avoids NAT Gateway and interface VPC endpoints | Task has a public IP; protected by the security group only |
| RDS in private subnets | Database has no route from the internet | - |
| Files in S3, metadata and grants in PostgreSQL | DB stays small; authorization stays in one place (backend) | Two stores to keep consistent |
| Presigned URLs for downloads | Backend never touches the actual image bytes on download; bucket stays private | URL stays valid until expiry, even if access is revoked meanwhile |
| Own auth (BCrypt + JWT) instead of Cognito | Easier local development and testing | We maintain security-critical code ourselves |

## 3. Software Delivery Process

```mermaid
flowchart LR
    C[Commit / PR] --> B[Build<br/>Maven + dotnet]
    B --> UT[Unit tests<br/>JUnit, Mockito]
    UT --> IT[Integration tests<br/>Testcontainers + PostgreSQL]
    IT --> SA[Static analysis<br/>SonarCloud, CodeQL]
    SA --> SEC[Security scans<br/>gitleaks, Trivy, Checkov]
    SEC --> TP[terraform validate + plan]
    TP -->|merge to main / tag| IMG[Build and push image to GHCR]
    IMG --> TA[terraform apply]
    TA --> DEP[ECS service update<br/>S3 sync + CloudFront invalidation]
```

| Workflow | Trigger | Steps |
|---|---|---|
| `.github/workflows/backend-build.yml` | PR | Build and package|
| `.github/workflows/frontend-build.yml` | PR | Build and package|
| `.github/workflows/mutation.yml` | Daily at 00:00 | Mutation Testing |
| `.github/workflows/sonarqube.yml` | PR | SonarCloud |
| `.github/workflows/trivy.yml` | PR, push to main | Trivy |
| `.github/workflows/infra.yml` | PR | `terraform fmt -check -recusrive`, `validate` |
| `.github/workflows/deploy.yml` | Push to main | Docker build, Trivy scan, push to GHCR |

## 4. Local Development
Requires Docker, Java 25 and .NET 10. All commands start from the project root. On Windows, use Git Bash or WSL.

### 4.1 Backend and database
1. Copy `.env.example` to `.env`, open it in a text editor and replace every `replace_me`:

| Variable | Description | Example |
|---|---|---|
| `HOST_DB` | Host of the database, the port is always 5432 | `localhost` |
| `POSTGRES_DB` | Name of the database | `postgres` |
| `POSTGRES_PASSWORD` | Password of the database user `postgres` | any password |
| `ADMIN_CREATION` | Creates an admin on startup if no user exists yet | `true` |
| `ADMIN_USERNAME` | Username of this admin | `admin` |
| `ADMIN_PASSWORD` | Password of this admin | any password |
| `JWT_SECRET` | Key used to sign the login tokens, Base64 encoded and at least 32 bytes long | output of `openssl rand -base64 32` |
| `JWT_EXPIRATION` | Validity of a login token in seconds | `900` |
| `S3_BUCKET_NAME` | Name of the S3 bucket for images, must be set even if S3 is not used | any value |
| `S3_BUCKET_REGION` | AWS region of the bucket | `us-east-1` |
| `S3_BUCKET_ACTIVE` | `true` stores images in S3 (needs an existing bucket and AWS credentials), `false` in the database | `false` |
| `ASPNETCORE_ENVIRONMENT` | Environment of the frontend, only used if it runs in Docker | `Development` |
| `BACKEND_API_URL` | Backend URL for the frontend, only used if it runs in Docker | `http://host.docker.internal:8080` |

2. Build and start the database:
```bash
cd docker
docker compose up -d --build db
```

3. Go back to the project root and start the backend. It creates the tables and the admin, and runs on http://localhost:8080:
```bash
cd ..
cd backend
./mvnw spring-boot:run
```

### 4.2 Frontend
Start the frontend in a second terminal, then open http://localhost:5000 and log in with the admin from `.env`:
```bash
cd frontend
dotnet run
```

## 5. Deployment
Requires an AWS account with the role `LabRole` (AWS Learner Lab), Terraform, the AWS CLI, Docker and Java 25. All commands start from the project root. On Windows, use Git Bash or WSL.

1. Start the lab and copy the credentials from *AWS Details -> AWS CLI* into the file `~/.aws/credentials`. They have to be replaced after every lab restart. Test them with:
```bash
aws ec2 describe-availability-zones --region us-east-1
```

2. Copy `infra/terraform.tfvars.example` to `infra/terraform.tfvars`, open it in a text editor and replace every `replace_me`:

| Variable | Description | Example |
|---|---|---|
| `bucket_name` | Name of the S3 bucket for images, must be globally unique. Only lowercase letters, numbers and hyphens, 3 to 63 characters | `mini-moodle-<random-text>` |
| `admin_password` | Password of the application admin (username `admin`) | any password |
| `jwt_secret` | Key used to sign the login tokens, Base64 encoded and at least 32 bytes long | output of `openssl rand -base64 32` |

All other variables have default values, see `infra/variables.tf`.

3. Create the infrastructure without starting any tasks, since the image repositories are still empty. Creating the database can take up to 20 minutes:
```bash
terraform -chdir=infra init
terraform -chdir=infra apply -var="desired_count=0"
```

4. Build the images. Replace `<account-id>` with the output of the first command:
```bash
aws sts get-caller-identity --query Account --output text
ECR="<account-id>.dkr.ecr.us-east-1.amazonaws.com"

(cd backend && ./mvnw clean package -DskipTests)
docker build --platform linux/amd64 -f docker/Dockerfile -t "$ECR/mini-moodle-aws-backend:latest" .
docker build --platform linux/amd64 -f frontend/Dockerfile -t "$ECR/mini-moodle-aws-frontend:latest" ./frontend
```

5. Log in to ECR and push the images, in the same terminal as step 4:
```bash
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin "$ECR"
docker push "$ECR/mini-moodle-aws-backend:latest"
docker push "$ECR/mini-moodle-aws-frontend:latest"
```

6. Start the tasks and open the printed URL. It can take some minutes until the backend and frontend are ready, until then the page may show an error:
```bash
terraform -chdir=infra apply
terraform -chdir=infra output frontend_url
```

## 6. Repository Layout

```
.github/            GitHub Actions workflows and dependabot configuration
backend/            Spring Boot application and tests
database/           Database scripts
docker/             Docker files including: database
frontend/           C# Blazor + MudBlazor
infra/              Terraform (network, rds, alb, ecs, storage, cdn, dns, monitoring)
models/             architecture relevant graphs and .mds
```

## 7. Tests
The application implements the following tests:
- Backend:
  - Unit-Tests: Wrote tests with JUnit and AssertJ to verify the functionality of backend methods.
  - Integration-Tests: Testing the integration of multiple components e.g. DB and JDBC using testcontainers. S3 is simulated with a LocalStack container, so no AWS account is needed (S3ServiceIT).
  - System-Tests: Used to test end-to-end user workflows.
  - Smoke-Test: (NOT YET IMPLEMENTED) - Identifying the most important tests.
  - Flaky tests get caught by maven plugin.
  - Mutation-Tests: Mutation tests run every night at 00:00 and the result can be checked via badge.
- Frontend:
  - Unit-Tests created with Xunit and Integration tests with Microsoft's official `Microsoft.AspNetCore.Mvc.Testing` package
- General:
    - Regression-Tests: When changes are getting pushed to main the frontend and backend tests are running automatically, ensuring that nothing breaks. 

## 8. Security
- Dependabot: Checks Maven dependencies daily for vulnerabilities frontend and backend and weekly for GitHub Actions and Docker.
- GitHub Secret Scanning: Activated to automatically catch pushed secrets.
- Git-Leaks: Compare workflow - Used to catch pushed secrets with GitHub Actions.
- Trivy: Scanning for dependency vulnerabilities, secrets and of container images.

## 9. Backend
- JaCoCo: Used to generates reports showing covered and untested lines or branches.
- Checkstyle: Google Java Checkstyle rules are used and enforced locally via IntelliJ Plugin google-java-format.
- PMD: Static code analysis of Source Code for catching empty catch-blocks, complex code, etc.
- SpotBug: Static code analysis of compiled Byte Code catching NullPointerExceptions, etc.

## 9. AI-Usage
- General:
    - AI was used to improve the text’s clarity and correct grammar and spelling errors.
- Backend:
  - All Javadoc was generated by AI.
  - Test methods that end with "AI" are written by AI (for example in JWTFilterTest, S3ServiceIT or MaterialControllerTest). The majority was written by hand.
  - Small parts of S3Service and the integration into the controller are written by AI.
  - The backend system tests (BackendSystemIT) and their test data (system-test-data.sql) were only written by AI.
- Frontend:
    - UI was generated with Gemini Helium and Neon
    - Gemini was also asked to create ServiceExecutor wrapper for better exception handling
    - Creation of GitHub workflows files (frontend) was assisted by AI
    - Creation of frontend tests was heavily AI assisted
- Terraform:
    - The terraform setup is written by hand and validated by AI to work as intended. This includes minimal careless mistakes like mismatching ports between security groups.
