package s21.domain.entity;

public class Enemy extends Character {

    public enum EnemyType { ZOMBIE, VAMPIRE, GHOST, OGRE, SNAKE }

    private EnemyType type; // тип врага
    private int hostility;  // враждебность

    public Enemy(EnemyType type, int health, int maxHealth, int power, int agility, int hostility) {
        super(health, maxHealth, power, agility);
        this.type = type;
        this.hostility = hostility;
    }

    public EnemyType getType() {
        return type;
    }

    public int getHostility() {
        return hostility;
    }
}
