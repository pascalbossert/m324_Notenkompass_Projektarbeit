SONAR_HOST_URL ?= http://sonarqube:9000
SONAR_NETWORK ?= sonar-net
SONAR_SCANNER_IMAGE ?= sonarsource/sonar-scanner-cli

.PHONY: test clean coverage linting

test:
	mvn -f backend/pom.xml test

clean:
	mvn -f backend/pom.xml clean

coverage:
	mvn -f backend/pom.xml test
	mvn -f backend/pom.xml dependency:copy-dependencies -DoutputDirectory=target/dependency

# Set SONAR_TOKEN in the calling shell; Docker forwards it without printing it.
linting: coverage
	docker run --rm -e SONAR_HOST_URL="$(SONAR_HOST_URL)" -e SONAR_TOKEN --network $(SONAR_NETWORK) -v "$(CURDIR):/usr/src" $(SONAR_SCANNER_IMAGE)
