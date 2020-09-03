# Note that this is inteded for development only. 
# Passwords are hardcoded here and must not to be used in production!
TRAEFIK_DIR ?= $(dir $(CURDIR))traefik
DEV_DOMAIN ?= dev.jkldsa.com
NAME=polywiki
GRADLE_VERSION=4.9

CONF_APP=build/classes/artifacts/$(NAME)/exploded/$(NAME).war/WEB-INF/classes/appilis.application.properties
CONF_HIB=build/classes/artifacts/$(NAME)/exploded/$(NAME).war/WEB-INF/classes/hibernate.cfg.xml

.PHONY: print
print:
	@echo "PWD:         $(PWD)"
	@echo "CURDIR:      $(CURDIR)"
	@echo "TRAEFIK_DIR: $(TRAEFIK_DIR)"
	@echo "NAME:        $(NAME)"
	@echo "DEV_DOMAIN:  $(DEV_DOMAIN)"

.PHONY: build
build: .env
	docker-compose run app /bin/bash -c 'cd /srv/tomcat/$(NAME)/private/$(NAME)/ && /opt/apps/gradle/gradle-$(GRADLE_VERSION)/bin/gradle war'

.PHONY: rebuild
rebuild:
	make build
	touch Makefile && make devconfigs
	make reload

.PHONY: stage
stage:
	rm -f $(CONF_APP) $(CONF_HIB)
	make build
# 	fab failoverOnly deploy:version=$$(date +%F)
	./bin/deploy.sh -v $$(date +%F) -u stag

.PHONY: deploy
deploy:
	rm -f $(CONF_APP) $(CONF_HIB)
	make build
# 	fab prod deploy:version=$$(date +%F)
	./bin/deploy.sh -v $$(date +%F) -u prod

# ------------------------------------------------------------ docker

.PHONY: dkimg
dkimg:
	cd docker/app && docker build -t $(NAME) .

.PHONY: run
run: dkimg
	if ( docker ps -a | grep -q "$(NAME)-app" ) ; then docker rm "$(NAME)-app" ; fi
	docker run -it -v $(CURDIR):/opt/projects/$(NAME) -p 8080:8080 -p 8009:8009 --name $(NAME)-app $(NAME) 

.PHONY: debug
debug: dkimg
	if ( docker ps -a | grep -q "$(NAME)-dgb" ) ; then docker rm "$(NAME)-dbg" ; fi
	docker run -it -v $(CURDIR):/opt/projects/$(NAME) -p 8080:8080 -p 8009:8009 --name $(NAME)-dbg --entrypoint=/bin/bash $(NAME)

.PHONY: console
console:
	docker exec -it $(NAME)-app /bin/bash 

# ------------------------------------------------------------ docker-compose

.PHONY: traefik
traefik: $(TRAEFIK_DIR)
	cd $(TRAEFIK_DIR) && make up

.PHONY: up
up: .env traefik devconfigs
	docker-compose up -d

.PHONY: down
down:
	docker-compose down

.PHONY: reload
reload:
	docker-compose stop app
	make up

.PHONY: logs
logs:
	docker-compose logs -f

.PHONY: applogs
applogs:
	docker-compose exec app bash -c 'tail -f /srv/tomcat/polywiki/logs/$(NAME).log'

.PHONY: ps
ps:
	docker-compose ps

.PHONY: shell
shell: up
	docker-compose exec app bash

# NB: seed and restore are only needed if you want to refresh as the db container 
#     always import the files when starting from scratch
MYSQL=docker-compose exec -T db bash -c 'mysql -u root --password=ROOT'
MYSQLDB=docker-compose exec -T db bash -c 'mysql -u root --password=ROOT $(NAME)'
.PHONY: seed
seed: .env
	# ./dev-script/mysql wait
	echo "DROP DATABASE IF EXISTS $(NAME);" | $(MYSQL)
	echo "GRANT ALL ON $(NAME).* TO '$(NAME)'@'%' IDENTIFIED BY 'PASSWORD' WITH GRANT OPTION; FLUSH PRIVILEGES ;" | $(MYSQL)
	cat install/db/0tables.sql | $(MYSQL)
	cat install/workstation/db/data.sql | $(MYSQLDB)

.PHONY: restore
restore: .env install/db/dump.sql.gz
	echo "DROP DATABASE IF EXISTS $(NAME);" | $(MYSQL)
	echo "GRANT ALL ON $(NAME).* TO '$(NAME)'@'%' IDENTIFIED BY 'PASSWORD' WITH GRANT OPTION; FLUSH PRIVILEGES ;" | $(MYSQL)
	cat install/db/0tables.sql | $(MYSQL)
	cat install/db/dump.sql | $(MYSQLDB)
	# gunzip --to-stdout install/db/dump.sql.gz | $(MYSQLDB)


install/db/dump.sql.gz:
	@echo "Please dump the production database into $@"
	[ -f install/db/dump.sql.gz ]

.PHONY: devconfigs
devconfigs: $(CONF_APP) $(CONF_HIB)

$(CONF_APP): src/main/resources/appilis.application.properties Makefile
	sed \
	  -e 's#^.*site.hostname .*$$#site.hostname = wiki.$(DEV_DOMAIN)#' \
	  -e 's#^.*fileService.server .*$$#fileService.server   = http://documents#' \
	  -e 's#^.*fileService.host .*$$#fileService.host     = documents#' \
	  -e 's#^.*fileService.username .*$$#fileService.username = test#' \
		-e 's#^.*fileService.password .*$$#fileService.password = test#' \
		$< > $@

$(CONF_HIB): src/main/resources/hibernate.cfg.xml Makefile
	sed \
		-e 's#^.*connection\.url.*$$#    <property name="connection.url">jdbc:mysql://db/$(NAME)?autoReconnect=true</property>#' \
	  -e 's#^.*connection\.username.*$$#    <property name="connection.username">root</property>#' \
	  -e 's#^.*connection\.password.*$$#    <property name="connection.password">ROOT</property>#' \
	  $< > $@

.env:
	if [ ! -f $@ ] ; then echo "DEV_DOMAIN=$(DEV_DOMAIN)" > $@ ; fi

.PHONY: edit done
edit:
	blackbox_decrypt_all_files

done:
	blackbox_edit_end src/main/resources/appilis.application.properties
