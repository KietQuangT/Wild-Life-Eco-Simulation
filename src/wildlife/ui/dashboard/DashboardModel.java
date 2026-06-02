package wildlife.ui.dashboard;

import wildlife.environment.Environment;
import wildlife.entity.Entity;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardModel {
    private Environment env;

    public DashboardModel(Environment env) { this.env = env; }

    public Map<String, Long> getPopulationStats() {
        synchronized (env.getEntities()) {
            return env.getEntities().stream()
                .collect(Collectors.groupingBy(e -> e.getClass().getSimpleName(), Collectors.counting()));
        }
    }
}