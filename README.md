## Mini red social con neo4j. Hecho con copilot para el curso de fundamentos de ITR.

Para ejecutar:
./gradlew run

Para levantar la base de datos:
docker run --name neo4j-social -p 7474:7474 -p 7687:7687 -d -e NEO4J_AUTH=neo4j/password123 neo4j:5

## Notas

-Se agrega hoobby como atributo adicional, con su respectivo sistema de recomendacion.
-Se agrega una constraint al inicializar la base de datos para hacer único el atributo nombre
-Queries de simple lectura en el código