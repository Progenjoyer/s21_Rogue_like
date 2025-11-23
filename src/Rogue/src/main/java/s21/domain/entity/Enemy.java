package s21.domain.entity;

import s21.domain.map.Field;
import s21.domain.utill.Direction;
import s21.domain.utill.Utillity;

import java.util.List;

public class Enemy extends Character {

    public enum EnemyType { ZOMBIE, VAMPIRE, GHOST, OGRE, SNAKE }

    private EnemyType type; // тип врага
    private int hostility;  // враждебность

    public Enemy(EnemyType type, int health, int maxHealth, int power, int agility, int hostility, Position position, Field field) {
        super(health, maxHealth, power, agility, position, field);
        this.type = type;
        this.hostility = hostility;
    }

    @Override
    public int calculateDamage() {
        int baseDamage = power;

        switch (type) {
            case ZOMBIE: break;
            case VAMPIRE:
                baseDamage = (int) (baseDamage * 1.1);
                break;
            case GHOST:
                baseDamage = (int) (baseDamage * 0.7);
                break;
            case OGRE:
                baseDamage = (int) (baseDamage * 1.5);
                break;
            case SNAKE:
                baseDamage = (int) (baseDamage * 1.2);
                break;
        }
        double random = 0.75 + (Math.random() * 0.5);
        int finalDamage = (int) Math.round(baseDamage * random);

        return Math.max(1, finalDamage);
    }

    @Override
    public double calculateHitChance(Character target) {
        if (target == null || !target.isAlive()) {
            return 0.0;
        }
        //  50% + (ловкость атакующего - ловкость цели)
        double hitChance = 50.0 + (this.agility - target.getAgility());

        return Math.max(5.0, Math.min(95.0, hitChance));
    }

    public void move() {
        Position start = this.getPosition();
        Position end = field.getPlayer().getPosition();
        List<Position> path = PathFinder.findPath(field.getField(), start, end, getType() == EnemyType.SNAKE);
        if (hostility > path.size()) {
           moveToPlayer();
        }
        else {
            randomMove();
        }
    }

    public void moveToPlayer() {
        Position start = this.getPosition();
        Position end = field.getPlayer().getPosition();
        List<Position> path = PathFinder.findPath(field.getField(), start, end, getType() == EnemyType.SNAKE);
        super.setPosition(path.getFirst());
    }

    public void randomMove() {
        Direction d = Utillity.getRandomDirection(this.getPosition(), field, getType() == EnemyType.SNAKE);
        if (d == null) return;
        setDirection(d);
        super.moveCharacter();
    }


    public EnemyType getType() {
        return type;
    }

    public int getHostility() {
        return hostility;
    }

    @Override
    public String getDisplaySymbol() {
        switch (type) {
            case ZOMBIE: return "Z";
            case VAMPIRE: return "V";
            case GHOST: return "G";
            case OGRE: return "O";
            case SNAKE: return "S";
            default: return "E";
        }
    }
}
