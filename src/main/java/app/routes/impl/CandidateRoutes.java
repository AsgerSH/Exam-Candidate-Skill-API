package app.routes.impl;

import app.controllers.impl.CandidateController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class CandidateRoutes {
    private final CandidateController candidateController = new CandidateController();

    public EndpointGroup getRoutes() {
        return () -> {
            post("/", candidateController::create, Role.ADMIN);
            get("/", candidateController::readAll, Role.ANYONE);
            get("/{id}", candidateController::read, Role.ANYONE);
            put("/{id}", candidateController::update, Role.ADMIN);
            delete("/{id}", candidateController::delete, Role.ADMIN);

            // US-3
            put("/{candidateId}/skills/{skillId}", candidateController::linkSkill,  Role.ADMIN);
        };
    }
}
