package app.routes.impl;

import app.controllers.impl.SkillController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class SkillRoutes {
    private final SkillController skillController = new SkillController();

    public EndpointGroup getRoutes() {
        return () -> {
            post("/", skillController::create, Role.ADMIN);
            get("/", skillController::readAll, Role.ANYONE);
            get("/{id}", skillController::read, Role.ANYONE);
            put("/{id}", skillController::update, Role.ADMIN);
            delete("/{id}", skillController::delete, Role.ADMIN);

            // Linking
//            put("/{tripId}/guides/{guideId}", skillController::linkGuide, Role.ADMIN);
        };
    }
}
