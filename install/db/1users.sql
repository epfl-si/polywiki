# Security note: this is not the production password, it's used
# only for local development

CREATE USER IF NOT EXISTS 'polywiki'@'%' IDENTIFIED BY 'polywiki';
GRANT ALL PRIVILEGES ON polywiki.* TO 'polywiki'@'%';
FLUSH PRIVILEGES;
