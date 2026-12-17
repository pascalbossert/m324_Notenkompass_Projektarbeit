MAVEN ?= mvn
TEST_SELECTION ?=

SONAR_HOST_URL ?= http://sonarqube:9000
SONAR_NETWORK ?= sonar-net
SONAR_SCANNER_IMAGE ?= sonarsource/sonar-scanner-cli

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

# Set SONAR_TOKEN in the calling shell; Docker forwards it without printing it.
linting: coverage
	docker run --rm -e SONAR_HOST_URL="$(SONAR_HOST_URL)" -e SONAR_TOKEN --network $(SONAR_NETWORK) -v "$(CURDIR):/usr/src" $(SONAR_SCANNER_IMAGE)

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
