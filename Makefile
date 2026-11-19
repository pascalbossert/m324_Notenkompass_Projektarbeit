.PHONY: test clean

test:
	mvn -f backend/pom.xml test

clean:
	mvn -f backend/pom.xml clean