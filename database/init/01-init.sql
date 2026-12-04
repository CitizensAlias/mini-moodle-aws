CREATE TABLE users (
    user_id VARCHAR PRIMARY KEY,
    user_name VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    is_admin BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE materials (
    material_id VARCHAR PRIMARY KEY,
    type VARCHAR NOT NULL,
    display_name TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE text_material (
    text_id VARCHAR PRIMARY KEY REFERENCES materials (material_id) ON DELETE CASCADE,
    content TEXT NOT NULL
);

CREATE TABLE image_material (
    image_id VARCHAR PRIMARY KEY REFERENCES materials (material_id) ON DELETE CASCADE,
    s3_object_key VARCHAR NOT NULL
);

CREATE TABLE user_material_access (
    user_id VARCHAR NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    material_id VARCHAR NOT NULL REFERENCES materials (material_id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, material_id)
);
