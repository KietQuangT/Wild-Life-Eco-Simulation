package wildlife.ui.card;
import java.util.List;

import wildlife.entity.Entity;
import wildlife.environment.Environment;
public interface IRenderer {
	void drawMap(Environment env);
    
    // Truyền danh sách sinh vật vào để vẽ cục cựa
    void drawEntities(List<Entity> entities);
    
    // Báo hiệu: "Tính toán xong rồi, xuất hình ra đi!"
    void updateFrame();
}
