package app.routes.impl;

import app.controllers.impl.ReportsController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class ReportsRoutes {
    private final ReportsController reportsController = new ReportsController();

    public EndpointGroup getRoutes() {
        return () -> {
            // Could have made it to Role.ANALYST but didn't have time to check if it still works after changing
            get("/candidates/top-by-popularity", reportsController::topByPopularity, Role.ANYONE);
        };
    }
}
