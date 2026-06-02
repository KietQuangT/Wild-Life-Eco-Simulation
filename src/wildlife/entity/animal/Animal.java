package wildlife.entity.animal;

import java.util.List;
import wildlife.config.SimulationBalance;
import wildlife.entity.Entity;
import wildlife.entity.obstacle.Stone;
import wildlife.entity.plant.Apple;
import wildlife.entity.plant.Grass;
import wildlife.entity.plant.Tree;
import wildlife.environment.Environment;
import wildlife.environment.Map;
import wildlife.event.EventManager;
import wildlife.event.EventType;
import wildlife.simulation.EcologyStats;
import wildlife.strategy.FindWaterStrategy;
import wildlife.strategy.ScaredStrategy;
import wildlife.strategy.SurvivalStrategy;
import wildlife.util.Vector2D;

public abstract class Animal extends Entity {
	protected boolean hasBredThisSeason = false;
    protected double buffForest;
    protected int hp=100;
    protected double hunger;
    protected double maxHunger=100;
    protected double thirst;
    protected double maxThirst=100;
    protected double speed;
    protected SurvivalStrategy currentStrategy;
    private int lastBiomeColor = -1;
    protected double vision;
    protected boolean isDrinking=false;
    protected int eatingTimer = 0;
    protected int timeEat = 5000;
    protected Vector2D knownWaterLocation = null;
    protected Entity targetFood = null;
    protected boolean isGrabbed = false;
    protected double reproductionRate = 0.5;
    private static final long EDGE_DWELL_MS = 900;
    private static final long EDGE_RECOVERY_MS = 1200;
    private long edgeContactStartedAtMs = -1L;
    private long edgeRecoveryUntilMs = 0L;
    private boolean edgeRecoveryActive = false;
    /** Lực steering từ hồ: nhân thêm so với đóng góp tránh cây (cùng radar). Giá trị 2 = mạnh gấp đôi phần nước thuần so với một cây tương đương. */

    private static final double LAKE_STEERING_MULTIPLIER = 1.0;

    public Animal(double x, double y, Environment env) {
        super(x, y, env);
    }

    @Override
    public void setAlive(boolean alive) {
        if (this.isAlive && !alive) {
            EcologyStats stats = EcologyStats.get();
            if (stats != null) {
                String strategy = currentStrategy != null
                        ? currentStrategy.getClass().getSimpleName()
                        : "Unknown";
                stats.recordDeath(getClass().getSimpleName(), strategy);
            }
        }
        super.setAlive(alive);
    }

    /**
     * Terrestrial animals ({@code false} by default) cannot enter lake tiles.
     * Override to {@code true} for aquatic or amphibious species.
     */
    public void setHasBredThisSeason(boolean hasBred) {
        this.hasBredThisSeason = hasBred;
    }
    // thêm mới để hiển thị
    public boolean hasBredThisSeason() {
        return hasBredThisSeason;
    }
    public boolean canTraverseWater() {
        return false;
    }
    public boolean isGrabbed() { return isGrabbed; }
    public void setGrabbed(boolean grabbed) { this.isGrabbed = grabbed; }
    public Vector2D getKnownWaterLocation() { return knownWaterLocation; }
    public void setKnownWaterLocation(Vector2D loc) { this.knownWaterLocation = loc; }
    public boolean isDrinking() { return isDrinking; }
    public void setDrinking(boolean drinking) { this.isDrinking = drinking; }
    public int getLastBiomeColor() { return lastBiomeColor; }
    public void setLastBiomeColor(int color) { this.lastBiomeColor = color; }

    public double getVision() { return vision; }

    public double getPredatorAwarenessRadius() { return vision; }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }

    public SurvivalStrategy getCurrentStrategy() { return currentStrategy; }
    public void setCurrentStrategy(SurvivalStrategy s) { this.currentStrategy = s; }

    public double getBuffForest() { return buffForest; }
    public double getExactThirst() { return thirst; }
    public void setThirst(double thirst) { this.thirst = thirst; }
    public double getExactHunger() { return hunger; }
    public void setHunger(double hunger) { this.hunger = hunger; }
    // ── Getter mới cho StatPanel + EntityPopup ────────────────────────────────
    public int getHp()     { return hp; }
    public int getHunger() { return (int) hunger; }
    public int getThirst() { return (int) thirst; }
    protected int birthingTimer = 0; 
    
    // THÊM: Getter để UI (Renderer) có thể lấy thông tin vẽ dấu hiệu
    public boolean isBirthing() {
        return this.birthingTimer > 0;
    }
    public abstract void updateStrategy(Environment env);
    public abstract boolean eat(Entity food);
    public abstract boolean canEat(Entity food);
    public abstract void finishEating();

    public boolean isEatingInProgress() {
        return eatingTimer > 0
                && targetFood != null
                && targetFood.isAlive()
                && isCloseEnoughToEat(targetFood);
    }

    public boolean isCloseEnoughToEat(Entity food) {
        double dx = this.x - food.getX();
        double dy = this.y - food.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);
        double biteRange = (this.size / 2.0) + (food.getSize() / 2.0) + 2;
        return distance <= biteRange;
    }
    /**
     * Khứu giác: Trả về một hướng đi VỀ PHÍA NƯỚC nhưng bị lệch (nhiễu)
     * giúp con vật đi lảo đảo tìm nước tự nhiên hơn.
     */
    public Vector2D getWaterScentDirection(Environment env) {
        if (!(env instanceof Map)) return null;
        Map map = (Map) env;

        Vector2D randomWater = map.getRandomWaterPixel();
        if (randomWater == null) return null;

        // Tính hướng từ thú tới hồ nước
        Vector2D dir = randomWater.subtract(new Vector2D(this.x, this.y)).normalize();

        // THÊM NHIỄU (Bóp méo hướng đi): Lệch một góc ngẫu nhiên từ -45 đến +45 độ
        double angle = Math.atan2(dir.y, dir.x);
        double randomOffset = (Math.random() - 0.5) * (Math.PI / 2); 
        double newAngle = angle + randomOffset;

        return new Vector2D(Math.cos(newAngle), Math.sin(newAngle));
    }
    private boolean collidesWithOtherEntitiesAt(double nextX, double nextY) {
        List<Entity> allEntities = this.env.getEntities();
        for (Entity other : allEntities) {
            if (this == other || !other.isAlive()) continue;
            
            // XÓA BỎ CHẶN CỨNG ĐỐI VỚI ĐỘNG VẬT, CÂY VÀ ĐÁ.
            // Hệ thống resolvePhysicalOverlaps sẽ tự động tính toán lực đẩy để con vật trượt qua!
            if (other instanceof Animal || other instanceof Tree || other instanceof Stone) {
                continue; 
            }
            
            // Các thực thể cỏ, lá, quả rớt dưới đất thì đi xuyên qua thoải mái
            if (other instanceof Grass || other instanceof Apple) continue;

            double distanceX = nextX - other.getX();
            double distanceY = nextY - other.getY();
            double distance = Math.sqrt(distanceX * distanceX + distanceY * distanceY);
            if (2 * distance <= (this.getSize() + other.getSize())) return true;
        }
        return false; // Mọi thứ đều được thông qua để Physics giải quyết
    }

    private boolean isTerrainStepAllowed(double nextX, double nextY) {
        if (canTraverseWater()) return true;
        return this.env.isTerrestrialTerrainAt(nextX, nextY);
    }

    private boolean tryMoveTo(double nextX, double nextY) {
        if (!isTerrainStepAllowed(nextX, nextY)) return false;
        if (collidesWithOtherEntitiesAt(nextX, nextY)) return false;
        this.x = nextX;
        this.y = nextY;
        return true;
    }

    public boolean move(double dx, double dy) {
        if (dx == 0 && dy == 0) return true;

        if (tryMoveTo(this.x + dx, this.y + dy)) {
            return true;
        }

        boolean tryXFirst = Math.abs(dx) >= Math.abs(dy);
        return trySlideMove(dx, dy, tryXFirst) || trySlideMove(dx, dy, !tryXFirst);
    }
 // Thêm hàm trừu tượng này vào Animal.java
    protected abstract void reproduce(Environment env);

    @Override
    public void update(Environment env) {
        if (!isAlive()) return;
        if (this.isGrabbed) return;
        if (!this.canTraverseWater()) {
        	boolean isBreeding = false;
        	if (env.getClock() != null) {
        		isBreeding = env.getClock().isBreedingSeason();
        	}

        	// HẾT MÙA SINH SẢN -> RESET LẠI CỜ ĐỂ MÙA SAU ĐẺ TIẾP
        	if (!isBreeding) {
        		this.hasBredThisSeason = false; 
        	}

        	// --- XỬ LÝ KHÁT NƯỚC THEO MÙA ---
        	if (!isDrinking ) {
        		if (isBreeding) {
        			this.thirst -= SimulationBalance.THIRST_DECAY_BREEDING;
        		} else {
        			this.thirst -= SimulationBalance.THIRST_DECAY_NORMAL;
        		}
            
        		if (this.thirst <= 0) {
        			this.thirst = 0;
        			this.setAlive(false); 
        			return; 
        		}
        	}

        	// --- XỬ LÝ ĐÓI VÀ SINH SẢN ---
        	if (this.eatingTimer <= 0) { 
        		this.hunger -= SimulationBalance.HUNGER_DECAY_PER_TICK;
            
        		if (this.hunger <= 0) {
        			this.hunger = 0;
        			this.setAlive(false);
        			return; 
        		}

        		// CHỈ MÙA SINH SẢN VÀ CHƯA TỪNG ĐẺ/CỐ GẮNG ĐẺ MÙA NÀY
        		if (isBreeding && !this.hasBredThisSeason) {
                
        			if (this.hunger > SimulationBalance.BREEDING_MIN_HUNGER
        			        && this.thirst > SimulationBalance.BREEDING_MIN_THIRST
        			        && Math.random() < SimulationBalance.BREEDING_ROLL_CHANCE) {
                    
        				this.hasBredThisSeason = true; // Khóa lại
                    
        				if (Math.random() < this.reproductionRate) {
        					this.birthingTimer = SimulationBalance.BIRTHING_FRAMES;
        				} else {
        					this.hunger -= 10; // Đẻ thất bại
        				}
        			}
        		}
            
        		// ==========================================
        		// XỬ LÝ TRẠNG THÁI "ĐỨNG YÊN RẶN ĐẺ"
        		// ==========================================
        		if (this.birthingTimer > 0) {
        			this.birthingTimer--; // Trừ dần thời gian mỗi frame
                
        			// Khi bộ đếm về đúng 0 -> Thực sự đẻ con non ra
        			if (this.birthingTimer == 0) {
        				this.reproduce(env);
        				this.hunger -= SimulationBalance.BIRTH_HUNGER_COST;
        			}
                
        			// Lệnh return này CỰC KỲ QUAN TRỌNG: 
        			// Nó chặn đứng toàn bộ code di chuyển và AI (updateStrategy) ở bên dưới.
        			return; 
        		}
        	}
        }
        env.applySurvivalRules(this);
        this.updateStrategy(env);

        if (this.currentStrategy instanceof ScaredStrategy) {
            if (this.targetFood instanceof Animal) {
                ((Animal) this.targetFood).setGrabbed(false);
            }
            this.eatingTimer = 0;
            this.targetFood = null;
        }

        if (this.eatingTimer > 0) {
            if (targetFood == null || !targetFood.isAlive() || !this.isCloseEnoughToEat(targetFood)) {
                if (this.targetFood instanceof Animal) {
                    ((Animal) this.targetFood).setGrabbed(false);
                }
                this.eatingTimer = 0;
                this.targetFood = null;
            } else {
                this.eatingTimer -= 30;
                if (this.eatingTimer <= 0) this.finishEating();
                return;
            }
        }

        if (currentStrategy != null) currentStrategy.executeAction(this, env);
        applyEdgeRecovery(env);
        this.resolvePhysicalOverlaps();
        double half = size / 2.0;
        if (this.getX() < half) this.x = half;
        else if (this.getX() > env.getWidth() - half) this.x = env.getWidth() - half;
        if (this.getY() < half) this.y = half;
        else if (this.getY() > env.getHeight() - half) this.y = env.getHeight() - half;
    }

    public Vector2D getObstacleAvoidanceVector(double radarRadius) {
        Vector2D avoidanceVector = new Vector2D(0, 0);

        // 1. Tránh hồ nước (Vùng ranh giới mềm, vẫn cần lực đẩy nhẹ để không đi loanh quanh mép hồ)
        if (!canTraverseWater()) {
            boolean isThirsty = (this.currentStrategy instanceof FindWaterStrategy);
            if (!isThirsty) {
                Vector2D waterAvoid = this.env.getWaterAvoidanceVector(this.x, this.y, radarRadius);
                avoidanceVector = avoidanceVector.add(waterAvoid.multiply(LAKE_STEERING_MULTIPLIER));
            }
        }

        // 2. Lách mềm đồng loại (Chỉ đẩy RẤT NHẸ để bầy đàn tản ra, không đẩy mạnh gây quay mòng mòng)
        List<Entity> nearbyEntities = this.env.getEntitiesInRadius(this.x, this.y, this.size * 1.5);
        for (Entity other : nearbyEntities) {
            if (other instanceof Animal && other != this) {
                Vector2D pushDir = new Vector2D(this.x - other.getX(), this.y - other.getY());
                if (pushDir.length() > 0) {
                    // Lực đẩy chỉ 0.2 (Rất nhỏ) để trượt mượt mà
                    avoidanceVector = avoidanceVector.add(pushDir.normalize().multiply(0.2)); 
                }
            }
        }

        // Chốt chặn giới hạn lực đẩy để không làm nhiễu hướng đi chính
        if (avoidanceVector.length() > 0.5) {
            avoidanceVector = avoidanceVector.normalize().multiply(0.5);
        }

        return avoidanceVector;
    }
    /**
     * HỆ THỐNG VẬT LÝ: Đẩy nhau ra nếu bị kẹt lún vào nhau (Overlapping)
     */
    /**
     * HỆ THỐNG VẬT LÝ: Đẩy nhau ra và Trượt quanh gốc cây mượt mà
     */
    private void resolvePhysicalOverlaps() {
        List<Entity> nearbyEntities = this.env.getEntitiesInRadius(this.x, this.y, this.size * 2);
        
        for (Entity other : nearbyEntities) {
            if (this == other || !other.isAlive()) continue;

            boolean isAnimal = other instanceof Animal;
            // Kiểm tra vật cản cứng (Cây và Đá)
            boolean isSolidObstacle = (other instanceof Stone) || ((other instanceof Tree) && ((Tree) other).isSolidObstacle());

            // Chỉ xử lý xô đẩy Động vật, Cây và Đá
            if (!isAnimal && !isSolidObstacle) continue;	

            double dx = this.x - other.getX();
            double dy = this.y - other.getY();
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            double minSafeDistance = (this.getSize() / 2.0) + (other.getSize() / 2.0);

            if (distance > 0 && distance < minSafeDistance) {
                double overlap = minSafeDistance - distance;
                double pushX = 0, pushY = 0;

                if (isSolidObstacle) {
                    // CÂY/ĐÁ LÀ VẬT THỂ CHẾT (KHỐI LƯỢNG VÔ CỰC)
                    // Thú sẽ bị gốc cây đẩy văng ra 100%, kết hợp với hướng đi tới sẽ tạo ra hiệu ứng trượt vòng quanh gốc!
                    pushX = (dx / distance) * overlap;
                    pushY = (dy / distance) * overlap;
                } else {
                    // Thú xô thú (Đẩy theo tỷ lệ kích thước)
                    double totalSize = this.getSize() + other.getSize();
                    double pushRatio = other.getSize() / totalSize; 
                    pushX = (dx / distance) * overlap * pushRatio;
                    pushY = (dy / distance) * overlap * pushRatio;
                }

                if (isTerrainStepAllowed(this.x + pushX, this.y + pushY)) {
                    this.x += pushX;
                    this.y += pushY;
                }
            }
        }
    }
    // đẻ con cho mọi loài
    
    private boolean trySlideMove(double dx, double dy, boolean tryXFirst) {
        boolean moved = false;

        if (tryXFirst) {
            if (dx != 0 && tryMoveTo(this.x + dx, this.y)) {
                moved = true;
            }
            if (dy != 0 && tryMoveTo(this.x, this.y + dy)) {
                moved = true;
            }
        } else {
            if (dy != 0 && tryMoveTo(this.x, this.y + dy)) {
                moved = true;
            }
            if (dx != 0 && tryMoveTo(this.x + dx, this.y)) {
                moved = true;
            }
        }

        return moved;
    }
    private void applyEdgeRecovery(Environment env) {
        if (env == null || this.isDrinking || this.eatingTimer > 0 || this.birthingTimer > 0) {
            resetEdgeRecovery();
            return;
        }

        long now = System.currentTimeMillis();
        double hardMargin = Math.max(10.0, this.size * 0.9);
        double triggerMargin = Math.max(26.0, this.size * 1.8);
        double releaseMargin = Math.max(42.0, this.size * 2.8);

        Vector2D hardInward = getEdgeRecoveryDirection(env, hardMargin);
        Vector2D triggerInward = getEdgeRecoveryDirection(env, triggerMargin);
        Vector2D releaseInward = getEdgeRecoveryDirection(env, releaseMargin);

        if (!edgeRecoveryActive) {
            if (hardInward.length() > 0) {
                edgeRecoveryActive = true;
                edgeRecoveryUntilMs = now + EDGE_RECOVERY_MS;
            } else if (triggerInward.length() == 0) {
                resetEdgeRecovery();
                return;
            } else if (edgeContactStartedAtMs < 0L) {
                edgeContactStartedAtMs = now;
            } else if (now - edgeContactStartedAtMs < EDGE_DWELL_MS) {
                return;
            } else {
                edgeRecoveryActive = true;
                edgeRecoveryUntilMs = now + EDGE_RECOVERY_MS;
            }
        } else if (releaseInward.length() == 0 && now >= edgeRecoveryUntilMs) {
            resetEdgeRecovery();
            return;
        }

        Vector2D recoverySource = hardInward.length() > 0
                ? hardInward
                : (releaseInward.length() > 0 ? releaseInward : triggerInward);
        if (recoverySource.length() == 0) {
            return;
        }

        Vector2D recoveryDir = recoverySource.normalize();
        double edgeDepth = Math.min(1.0, recoverySource.length());
        double recoverySpeed = Math.max(this.getSpeed() * (0.85 + 0.4 * edgeDepth), 1.0);
        boolean moved = this.move(recoveryDir.x * recoverySpeed, recoveryDir.y * recoverySpeed);
        if (!moved && now >= edgeRecoveryUntilMs) {
            edgeRecoveryUntilMs = now + 300;
        }
    }

    private Vector2D getEdgeRecoveryDirection(Environment env, double margin) {
        double left = Math.max(0.0, margin - this.x);
        double right = Math.max(0.0, this.x - (env.getWidth() - margin));
        double top = Math.max(0.0, margin - this.y);
        double bottom = Math.max(0.0, this.y - (env.getHeight() - margin));

        double steerX = (left / margin) - (right / margin);
        double steerY = (top / margin) - (bottom / margin);
        return new Vector2D(steerX, steerY);
    }

    private void resetEdgeRecovery() {
        edgeContactStartedAtMs = -1L;
        edgeRecoveryUntilMs = 0L;
        edgeRecoveryActive = false;
    }
protected void onBirth(Animal baby) {
        EventManager.addEvent(
            EventType.BIRTH,
            this.getClass().getSimpleName()
            + " gave birth to "
            + baby.getClass().getSimpleName()
            + " at ("
            + (int)baby.getX() + ", "
            + (int)baby.getY() + ")"
        );
    }
    protected void onDrink() {
        EventManager.addEvent(
            EventType.DRINK, 
            this.getClass().getSimpleName()
            + " is drinking water at ("
            + (int)this.getX() + ", "
            + (int)this.getY() + ")"
        );
    }
    
}

