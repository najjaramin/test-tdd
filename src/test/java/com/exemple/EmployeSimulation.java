package com.exemple;

/*
 * ============================================================================
 * EXERCICE 6 : TESTS DE PERFORMANCE AVEC GATLING
 * ============================================================================
 */

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class EmployeSimulation extends Simulation {

    // =========================================================================
    // CONFIGURATION HTTP
    // =========================================================================

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json")
            .userAgentHeader("Gatling Performance Test");

    // =========================================================================
    // DONNÉES DE TEST
    // =========================================================================

    private static final String[] NOMS = {
            "Salah",
            "Amar",
            "Eya",
            "Karim",
            "Sofia",
            "Ahmed",
            "Leila",
            "Mohamed"
    };

    private static final String[] DEPARTEMENTS = {
            "Informatique",
            "RH",
            "Commercial",
            "Marketing",
            "Finance",
            "Logistique"
    };

    private static final double[] SALAIRES = {
            2500,
            3000,
            3500,
            4000,
            4500,
            5000
    };

    // =========================================================================
    // SCÉNARIO NORMAL
    // =========================================================================

    ScenarioBuilder scenarioNormal = scenario("Consultation employés - Charge normale")

            // Pause aléatoire
            .pause(1, 3)

            // GET tous les employés
            .exec(
                    http("GET - Liste employés")
                            .get("/api/employes")
                            .check(status().is(200))
            )

            .pause(1)

            // GET employé 1
            .exec(
                    http("GET - Employé 1")
                            .get("/api/employes/1")
                            .check(status().is(200))
            )

            .pause(1)

            // GET employé 2
            .exec(
                    http("GET - Employé 2")
                            .get("/api/employes/2")
                            .check(status().is(200))
            )

            .pause(1)

            // GET employé 3
            .exec(
                    http("GET - Employé 3")
                            .get("/api/employes/3")
                            .check(status().is(200))
            )

            .pause(1)

            // POST création employé
            .exec(
                    http("POST - Créer employé")
                            .post("/api/employes")
                            .body(
                                    StringBody(session -> {

                                        int index = (int) (Math.random() * NOMS.length);
                                        int deptIndex = (int) (Math.random() * DEPARTEMENTS.length);
                                        int salaireIndex = (int) (Math.random() * SALAIRES.length);

                                        return String.format(
                                                "{\"nom\":\"Test-%d-%s\",\"departement\":\"%s\",\"salaire\":%.0f}",
                                                System.currentTimeMillis(),
                                                NOMS[index],
                                                DEPARTEMENTS[deptIndex],
                                                SALAIRES[salaireIndex]
                                        );
                                    })
                            )
                            .asJson()
                            .check(status().in(200, 201))
            );

    // =========================================================================
    // SCÉNARIO STRESS
    // =========================================================================

    ScenarioBuilder scenarioStress = scenario("Consultation employés - Stress")

            .pause(0, 1)

            .exec(
                    http("GET - Liste employés stress")
                            .get("/api/employes")
                            .check(status().is(200))
            )

            .pause(0, 1)

            .exec(
                    http("GET - Employé stress")
                            .get("/api/employes/1")
                            .check(status().is(200))
            )

            .pause(0, 1)

            .exec(
                    http("POST - Stress employé")
                            .post("/api/employes")
                            .body(
                                    StringBody(
                                            "{\"nom\":\"StressTest\",\"departement\":\"Performance\",\"salaire\":5000}"
                                    )
                            )
                            .asJson()
                            .check(status().in(200, 201))
            );

    // =========================================================================
    // SETUP PRINCIPAL
    // =========================================================================

    {
        setUp(

                // Charge normale
                scenarioNormal.injectOpen(

                        rampUsers(30)
                                .during(Duration.ofSeconds(10)),

                        constantUsersPerSec(5)
                                .during(Duration.ofSeconds(30))

                ).protocols(httpProtocol)

        ).assertions(

                global().successfulRequests().percent().gt(99.0),

                global().responseTime().percentile(95).lt(300),

                global().responseTime().max().lt(1000),

                global().responseTime().mean().lt(200)

        );
    }

    // =========================================================================
    // CLASSE TEST DE STRESS
    // =========================================================================

    public static class EmployeStressSimulation extends Simulation {

        HttpProtocolBuilder httpProtocol = http
                .baseUrl("http://localhost:8080")
                .acceptHeader("application/json");

        ScenarioBuilder scenarioStress = scenario("Test de charge - 200 utilisateurs")

                .pause(0, 1)

                .exec(
                        http("GET /api/employes")
                                .get("/api/employes")
                                .check(status().is(200))
                )

                .pause(0, 1)

                .exec(
                        http("GET /api/employes/1")
                                .get("/api/employes/1")
                                .check(status().is(200))
                )

                .pause(0, 1)

                .exec(
                        http("GET /api/employes/2")
                                .get("/api/employes/2")
                                .check(status().is(200))
                );

        {
            setUp(

                    scenarioStress.injectOpen(

                            rampUsers(200)
                                    .during(Duration.ofSeconds(20)),

                            constantUsersPerSec(20)
                                    .during(Duration.ofSeconds(30))

                    ).protocols(httpProtocol)

            ).assertions(

                    global().responseTime().percentile(95).lt(1000),

                    global().successfulRequests().percent().gt(95.0)

            );
        }
    }
}