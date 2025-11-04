package app.routes;

import app.routes.impl.CandidateRoutes;
import app.routes.impl.SkillRoutes;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.path;

public class Routes {

    private final SkillRoutes skillRoutes = new SkillRoutes();
    private final CandidateRoutes candidateRoutes = new CandidateRoutes();

    public EndpointGroup getRoutes() {
        return () -> {
            path("/skills", skillRoutes.getRoutes());
            path("/candidates", candidateRoutes.getRoutes());
        };
    }
}
