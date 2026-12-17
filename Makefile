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
