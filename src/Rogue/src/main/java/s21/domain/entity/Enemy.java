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

    public void fight(Player player) {
        double hitChanceAtt = this.calculateHitChance(player);
        double rollAtt = Math.random() * 100.0;
        field.pushMessage(this.getType() + " атакует: шанс=" + String.format("%.1f", hitChanceAtt) + "%");
        if (rollAtt <= hitChanceAtt) {
            int dmg = this.calculateDamage();
            player.takeDamage(dmg);
            field.pushMessage(this.getType() + " попал: -" + dmg + " HP (Игрок: " + player.getHealth() + "/" + player.getMaxHealth() + ")");
        } else {
            field.pushMessage(this.getType() + " промахнулся.");
        }
        double hitChanceDef = player.calculateHitChance(this);
        double rollDef = Math.random() * 100.0;
        field.pushMessage("Игрок контратакует: шанс=" + String.format("%.1f", hitChanceDef) + "%");
        if (rollDef <= hitChanceDef) {
            int dmg2 = player.calculateDamage();
            this.takeDamage(dmg2);
            field.pushMessage("Игрок попал: -" + dmg2 + " HP (Враг: " + this.getHealth() + "/" + this.getMaxHealth() + ")");
        } else {
            field.pushMessage("Игрок промахнулся.");
        }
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
        System.out.println("path size = " + path.size());
        System.out.println("hostility = " + hostility);
        if (hostility > (path.size()-5)) {
            System.out.println("Enemy to Player " + getType());
            if (path.size() < 3) {
                fight(field.getPlayer());
            }
            else {
                moveToPlayer();
            }
        } else {
            randomMove();
        }
    }

    public void moveToPlayer() {
        Position start = this.getPosition();
        Position end = field.getPlayer().getPosition();
        List<Position> path = PathFinder.findPath(field.getField(), start, end, getType() == EnemyType.SNAKE);
        super.setPosition(path.get(1));
    }

    public void randomMove() {
        Position pos = this.getPosition();
        Direction d = Utillity.getRandomDirection(pos, field, getType() == EnemyType.SNAKE);
        if (d == null) {
            return;
        }
        Position target = switch (d) {
            case UP -> pos.up();
            case DOWN -> pos.down();
            case LEFT -> pos.left();
            case RIGHT -> pos.right();
            case UPLEFT -> new Position(pos.x() - 1, pos.y() - 1);
            case UPRIGHT -> new Position(pos.x() + 1, pos.y() - 1);
            case DOWNLEFT -> new Position(pos.x() - 1, pos.y() + 1);
            case DOWNRIGHT -> new Position(pos.x() + 1, pos.y() + 1);
            default -> pos;
        };
        setDirection(d);
        super.moveCharacter();
    }


    public EnemyType getType() {
        return type;
    }

    public int getHostility() {
        return hostility;
    }
}
