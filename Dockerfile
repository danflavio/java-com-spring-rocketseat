FROM ubuntu:lastest AS build

RUN apt-get update
RUN apt-get install -y zulu17-jdk
RUN apt-get install -y maven

COPY . . 

RUN mvn clean package -DskipTests

EXPOSE 8080

COPY --from=build target/todolist-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
