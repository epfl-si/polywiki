# Security note: this is not the production password, it's used
# only for local development

GRANT ALL on polywiki.* TO polywiki@localhost IDENTIFIED BY 'polywiki';

GRANT ALL on polywiki.* TO polywiki@localhost.localdomain IDENTIFIED BY 'polywiki';
