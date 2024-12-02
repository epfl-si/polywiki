# Note that this is inteded for development only. 
# Passwords are hardcoded here and must not to be used in production!
# TODO: put build/classes/artifacts/polywiki/exploded/polywiki.war/WEB-INF/classes/{hibernate.cfg.xml,appilis.application.properties}
#       in keybase and remove them from the image.
-include .env
KEYBASE ?= /keybase
-include $(KEYBASE)/team/epfl_blogwiki/wiki_dev.env
VERSION=$$(cat VERSION)
TRAEFIK_DIR ?= $(dir $(CURDIR))traefik
DEV_DOMAIN ?= dev.jkldsa.com
NAME=polywiki
GRADLE_VERSION=4.9

export

CONF_APP=build/classes/artifacts/$(NAME)/exploded/$(NAME).war/WEB-INF/classes/appilis.application.properties
CONF_HIB=build/classes/artifacts/$(NAME)/exploded/$(NAME).war/WEB-INF/classes/hibernate.cfg.xml

# ------------------------------------------------------------------------ utils
.PHONY: print
## Print few ENV vars for debugging
print:
	@echo "PWD:         $(PWD)"
	@echo "CURDIR:      $(CURDIR)"
	@echo "TRAEFIK_DIR: $(TRAEFIK_DIR)"
	@echo "NAME:        $(NAME)"
	@echo "DEV_DOMAIN:  $(DEV_DOMAIN)"
## Clean project temporary files
clean:
	rm tmp/cachebuster
# ------------------------------------------------------------------- dev server
.PHONY: applogs down logs ps reload shell traefik up 

applogs:
	docker-compose exec app bash -c 'tail -f /srv/tomcat/polywiki/logs/$(NAME).log'

## Shut down dev app (docker compose down)
down:
	docker-compose down

## Show all services logs (docker compose logs -f)
logs:
	docker-compose logs -f

## List running services (docker compose ps)
ps:
	docker-compose ps

## Reload the main app
reload:
	docker-compose stop app
	make up

## Fire up a shell on the main app container
shell: up
	docker-compose exec app bash

traefik: $(TRAEFIK_DIR)
	cd $(TRAEFIK_DIR) && make up

up: traefik
	docker-compose up -d

# --------------------------------------------------------------------- database
.PHONY: restore seed

# NB: seed and restore are only needed if you want to refresh as the db container 
#     always import the files when starting from scratch
MYSQL=docker-compose exec -T db bash -c 'mariadb -u root --password=ROOT'
MYSQLDB=docker-compose exec -T db bash -c 'mariadb -u root --password=ROOT $(NAME)'

## Restore the dev database from a dump
restore: tmp/dump.sql.gz
	gunzip --to-stdout $< | $(MYSQLDB)

## Reset the dev database as a minimal empty instance
seed:
	echo "DROP DATABASE IF EXISTS $(NAME);" | $(MYSQL)
	echo "GRANT ALL ON $(NAME).* TO '$(NAME)'@'%' IDENTIFIED BY 'PASSWORD' WITH GRANT OPTION; FLUSH PRIVILEGES ;" | $(MYSQL)
	cat install/db/0tables.sql | $(MYSQL)
	cat install/db/dump.sql | $(MYSQLDB)	

.PHONY: tunnel
TUNNEL=-L 5433:127.0.0.1:3306 kis@kissrv121.epfl.ch -f sleep 60
## Fireup an ssh tunnel allowing the scripts in the ror dir to connect to the production DB
tunnel:
	(ps aux | grep -q "[ssh] $(TUNNEL)") || ssh $(TUNNEL)

tmp/dump.sql.gz:
	@echo "Please dump the production database into $@"
	[ -f $@ ]

# ---------------------------------------------------------------- docker images

.PHONY: dimage dimage_openshift dimage_prod

## Build the docker image for the main application
dimage: tmp/cachebuster
	docker build -t $(NAME) -f docker/app/Dockerfile ./
	docker build -t $(NAME)_proxy -f docker/proxy/Dockerfile ./

## Force rebuilding of the docker image for the main application
redimage:
	docker build --no-cache -t $(NAME) -f docker/app/Dockerfile ./
	docker build --no-cache -t $(NAME)_proxy -f docker/proxy/Dockerfile ./

## Push app image to Quay for it to be readable from openshift 4
push_openshift: dimage
	docker login quay-its.epfl.ch
	docker image tag $(NAME):latest quay-its.epfl.ch/svc0041/$(NAME):$(VERSION)
	docker image tag $(NAME)_proxy:latest quay-its.epfl.ch/svc0041/$(NAME)_proxy:$(VERSION)
	docker push quay-its.epfl.ch/svc0041/$(NAME):$(VERSION)
	docker push quay-its.epfl.ch/svc0041/$(NAME)_proxy:$(VERSION)
	docker logout quay-its.epfl.ch

tmp/cachebuster:
	echo "ciao" > $@

# ------------------------------------------------------------------------------
.PHONY: help
help:
	@cat Makefile | gawk 'BEGIN{print "Available rules:";} /^# ---+ /{gsub(/ -+/,"", $$0); printf("\n%s:\n", $$0);} /^##/{gsub("^##", "", $$0); i=$$0; getline; gsub(/:.*$$/, "", $$0); printf("%-16s  %s\n", $$0, i);}'
