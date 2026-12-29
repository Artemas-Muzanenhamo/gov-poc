FROM amazoncorretto:21-al2023-headless AS discovery-server
# copy JAR into image
COPY build/libs/discovery-server-*.jar /discovery-server.jar
# expose port
EXPOSE 8761
# run application with this command line
CMD ["java", "-jar", "/discovery-server.jar"]
