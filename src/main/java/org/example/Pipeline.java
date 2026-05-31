package org.example;

public class Pipeline {

    public static void main(String[] args) throws Exception {

        String baseFolder = "data/";

        String rmlFile = baseFolder + "mapping.ttl";
        String rmlOutputFile = baseFolder + "output_java.ttl";
        String ontologyFile = baseFolder + "F1_Ontology.owl";

        String repositoryName = "MiniProject";

        RMLMapping m = new RMLMapping();
        m.start(rmlFile, rmlOutputFile);

        Repository r = new Repository();
        r.start(repositoryName, ontologyFile, rmlOutputFile);

        System.out.println("\nPipeline completed successfully.");
    }
}