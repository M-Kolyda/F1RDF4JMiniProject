package org.example;

import be.ugent.rml.Executor;
import be.ugent.rml.Utils;
import be.ugent.rml.records.RecordsFactory;
import be.ugent.rml.store.QuadStore;
import be.ugent.rml.store.QuadStoreFactory;
import be.ugent.rml.store.RDF4JStore;
import be.ugent.rml.term.NamedNode;

import java.io.*;

public class RMLMapping {

    public void start(String rmlFile,
                      String rmlOutputFile) {

        try {

            File mappingFile = new File(rmlFile);

            String parent = mappingFile.getParent();

            System.out.println("Mapping file: " + mappingFile.getAbsolutePath());
            System.out.println("Mapping parent folder: " + parent);

            String[] csvFiles = {
                    "drivers.csv",
                    "constructors.csv",
                    "circuits.csv",
                    "seasons.csv",
                    "races.csv",
                    "results.csv",
                    "lap_times.csv",
                    "pit_stops.csv",
                    "driver_standings.csv",
                    "constructor_standings.csv",
                    "constructor_results.csv",
                    "status.csv",
                    "qualifying.csv",
                    "sprint_results.csv"
            };

            for (String csv : csvFiles) {
                File file = new File(parent, csv);
                System.out.println(csv + " exists: " + file.exists()
                        + " | size: " + file.length() + " bytes"
                        + " | path: " + file.getAbsolutePath());
            }

            // Base IRI from @base directive
            String baseIRI =
                    Utils.getBaseDirectiveTurtle(
                            mappingFile.getAbsolutePath());

            // Load mapping file
            InputStream mappingStream =
                    new FileInputStream(mappingFile);

            // Parse mapping into QuadStore
            QuadStore rmlStore =
                    QuadStoreFactory.read(mappingStream);

            mappingStream.close();

            // Base path for CSV files
            RecordsFactory factory =
                    new RecordsFactory(
                            mappingFile.getParent());

            // Output store
            QuadStore outputStore =
                    new RDF4JStore();

            // Create executor
            Executor executor =
                    new Executor(
                            rmlStore,
                            factory,
                            outputStore,
                            baseIRI,
                            null
                    );

            // Execute mapping
            QuadStore result =
                    executor.execute(null)
                            .get(new NamedNode(
                                    "rmlmapper://default.store"));

            // Write RDF output
            Writer output =
                    new FileWriter(rmlOutputFile);

            result.write(output, "turtle");

            output.close();

            System.out.println(
                    "\nRML mapping completed successfully.");

            System.out.println(
                    "Output written to: " +
                            rmlOutputFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}