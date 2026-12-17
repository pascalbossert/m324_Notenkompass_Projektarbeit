MAVEN ?= mvn
TEST_SELECTION ?=

.PHONY: test test-fast clean coverage linting

test:
	$(MAVEN) -B -f backend/pom.xml test $(TEST_SELECTION)

test-fast:
	$(MAKE) test TEST_SELECTION="-Dtest=*,!SubjectPostgresTest"

clean:
	mvn -f backend/pom.xml clean

coverage:
	mvn -f backend/pom.xml test
	mvn -f backend/pom.xml dependency:copy-dependencies -DoutputDirectory=target/dependency

.PHONY: checkstyle pmd spotbugs eslint
linting: checkstyle pmd spotbugs eslint

checkstyle:
	$(MAVEN) -B -f backend/pom.xml checkstyle:check

pmd:
	$(MAVEN) -B -f backend/pom.xml pmd:check

spotbugs:
	$(MAVEN) -B -f backend/pom.xml compile spotbugs:check

# The stamp marks a successful install of the locked dependency versions.
frontend/node_modules/.m324-installed: frontend/package-lock.json frontend/package.json
	cd frontend && npm ci
	node -e "require('node:fs').closeSync(require('node:fs').openSync('$@', 'w'))"

eslint: frontend/node_modules/.m324-installed
	cd frontend && npm run lint

DOCKER_EXERCISE_LABEL := ch.bbzw.m324.exercise=dependencies
DOCKER_EXERCISE_CONTAINERS = $(shell docker ps -aq --filter label=$(DOCKER_EXERCISE_LABEL))
DOCKER_EXERCISE_IMAGES = $(shell docker image ls --format "{{.Repository}}:{{.Tag}}" --filter reference=grade-compass-backend --filter reference=grade-compass-frontend)

.PHONY: docker docker-clean docker-frontend

docker:
	docker build -t grade-compass-backend:latest backend

docker-clean:
	$(if $(DOCKER_EXERCISE_CONTAINERS),docker rm -f $(DOCKER_EXERCISE_CONTAINERS))
	docker compose -f backend/compose.yaml down
	$(if $(DOCKER_EXERCISE_IMAGES),docker image rm $(DOCKER_EXERCISE_IMAGES))

docker-frontend:
	docker build -t grade-compass-frontend:latest frontend

# The native image targets run on the Linux runner.
REGISTRY ?= ghcr.io
REPOSITORY ?= pascalbossert/m324_notenkompass_projektarbeit
IMAGE ?= $(REGISTRY)/$(REPOSITORY)/backend
TAG ?= $(or $(GITHUB_SHA),local)

.PHONY: native-deps native image registry-login push
native-deps:
	sudo apt-get update
	sudo apt-get install -y zlib1g-dev

native:
	$(MAVEN) -B -f backend/pom.xml -Pnative native:compile -DskipTests

image: native
	docker build -f backend/Dockerfile.native --label "org.opencontainers.image.source=https://github.com/$(REPOSITORY)" -t "$(IMAGE):$(TAG)" -t "$(IMAGE):latest" backend

registry-login:
	@printf '%s\n' "$${REGISTRY_TOKEN:?Set REGISTRY_TOKEN}" | docker login "$(REGISTRY)" -u "$${REGISTRY_USER:?Set REGISTRY_USER}" --password-stdin

push: registry-login
	docker push "$(IMAGE):$(TAG)"
	docker push "$(IMAGE):latest"

.PHONY: ssh-check
ssh-check:
	bash deploy/with-deploy-ssh.sh check

.PHONY: server-setup
server-setup:
	bash deploy/with-deploy-ssh.sh setup

.PHONY: deploy
deploy:
	bash deploy/with-deploy-ssh.sh deploy "$(IMAGE):$(TAG)" "$(REGISTRY)"

PAGES_BASE ?= /m324_Notenkompass_Projektarbeit/

.PHONY: frontend-test frontend-build pages-build
frontend-test: frontend/node_modules/.m324-installed
	cd frontend && npm test -- --watch=false

frontend-build: frontend/node_modules/.m324-installed
	cd frontend && npm run build

pages-build: frontend/node_modules/.m324-installed
	cd frontend && npm run build -- --base-href "$(PAGES_BASE)"
	node frontend/configure-pages.mjs

.PHONY: db-up db-down backend-run frontend-run
db-up:
	docker compose -f backend/compose.yaml up -d

db-down:
	docker compose -f backend/compose.yaml down

backend-run:
	$(MAVEN) -B -f backend/pom.xml spring-boot:run

frontend-run: frontend/node_modules/.m324-installed
	cd frontend && npm start
