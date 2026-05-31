package org.example;

import org.eclipse.rdf4j.query.BindingSet;
import org.eclipse.rdf4j.query.TupleQuery;
import org.eclipse.rdf4j.query.TupleQueryResult;
import org.eclipse.rdf4j.repository.RepositoryConnection;
import org.eclipse.rdf4j.repository.http.HTTPRepository;
import org.eclipse.rdf4j.rio.RDFFormat;

import java.io.FileInputStream;

public class Repository {

    public void start(String repositoryName,
                      String ontologyFile,
                      String turtleFile) throws Exception {

        HTTPRepository repository =
                new HTTPRepository(
                        "http://localhost:7200/repositories/" + repositoryName);

      //  repository.init();

        RepositoryConnection connection =
                repository.getConnection();

        connection.clear();

        connection.begin();

        connection.add(
                new FileInputStream(ontologyFile),
                "",
                RDFFormat.RDFXML
        );

        connection.add(
                new FileInputStream(turtleFile),
                "",
                RDFFormat.TURTLE
        );

        connection.commit();

        System.out.println("Repository updated with ontology and RDF data.");

        String queryString =
                "PREFIX f1: <https://w3id.org/f1-ontology#>\n" +
                        "\n" +
                        "SELECT ?forename ?surname ?result\n" +
                        "WHERE {\n" +
                        "    ?result f1:resultForDriver ?driver .\n" +
                        "    ?driver f1:forename ?forename ;\n" +
                        "            f1:surname ?surname .\n" +
                        "}\n" +
                        "LIMIT 10";

        TupleQuery query =
                connection.prepareTupleQuery(queryString);

        try (TupleQueryResult result = query.evaluate()) {
            for (BindingSet solution : result) {
                System.out.println("Forename = " + solution.getValue("forename"));
                System.out.println("Surname = " + solution.getValue("surname"));
                System.out.println("Result = " + solution.getValue("result"));
                System.out.println();
            }
        }

        connection.close();
        repository.shutDown();
    }
}