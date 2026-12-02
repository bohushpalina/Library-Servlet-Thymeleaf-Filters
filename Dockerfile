 FROM tomcat:10.1-jdk21-temurin-noble

ENV PORT=10000

RUN sed -i 's/port="8080"/port="10000"/' \
    "$CATALINA_HOME/conf/server.xml"

COPY target/library.war \
     $CATALINA_HOME/webapps/ROOT.war

EXPOSE 10000

CMD ["catalina.sh", "run"]
