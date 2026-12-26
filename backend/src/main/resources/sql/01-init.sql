CREATE TABLE IF NOT EXISTS users
(
    user_id       UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    user_name     VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    is_admin      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS materials
(
    material_id  UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    type         VARCHAR(255) NOT NULL,
    display_name VARCHAR(255) NOT NULL,
    description  text,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS text_materials
(
    text_id UUID PRIMARY KEY REFERENCES materials (material_id) ON DELETE CASCADE,
    content TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS image_materials
(
    image_id      UUID PRIMARY KEY REFERENCES materials (material_id) ON DELETE CASCADE,
    s3_object_key VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS user_material_access
(
    user_id     UUID NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    material_id UUID NOT NULL REFERENCES materials (material_id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, material_id)
);