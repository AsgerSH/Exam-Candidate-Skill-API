package app.routes.impl;

import app.controllers.impl.ReportsController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class ReportsRoutes {
    private final ReportsController reportsController = new ReportsController();

    public EndpointGroup getRoutes() {
        return () -> {
            get("/candidates/top-by-popularity", reportsController::topByPopularity, Role.ANYONE);

        };
    }
}
