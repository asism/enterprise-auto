CREATE TABLE IF NOT EXISTS test_users (
    id BIGSERIAL PRIMARY KEY,
    alias VARCHAR(100) NOT NULL UNIQUE,
    username VARCHAR(255) NOT NULL,
    password_value TEXT NOT NULL,
    role VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Demo account for the public SauceDemo training site only. Replace for your QA app.
INSERT INTO test_users (alias, username, password_value, role)
VALUES ('saucedemo-standard', 'standard_user', 'secret_sauce', 'standard')
ON CONFLICT (alias) DO UPDATE SET username = EXCLUDED.username,
    password_value = EXCLUDED.password_value, role = EXCLUDED.role, active = TRUE, updated_at = NOW();
