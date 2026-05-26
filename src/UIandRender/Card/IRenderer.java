package UIandRender.Card;
import java.util.List;

import Entity.Entity;
import Environment.Environment;
public interface IRenderer {
	void drawMap(Environment env);
    
    // Truyền danh sách sinh vật vào để vẽ cục cựa
    void drawEntities(List<Entity> entities);
    
    // Báo hiệu: "Tính toán xong rồi, xuất hình ra đi!"
    void updateFrame();
}
