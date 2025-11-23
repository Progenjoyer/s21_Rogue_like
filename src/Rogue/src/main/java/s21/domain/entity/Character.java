package s21.domain.entity;

import s21.domain.utill.Direction;
import s21.domain.utill.Utillity;
import s21.domain.map.Field;

public abstract class Character {
    protected transient Field field;
    protected int health;  // здоровье
    protected int maxHealth;
    protected int power;  // сила
    protected int agility;  // ловкость
    protected Position position;
    protected Direction direction;

    public Character(int health, int maxHealth, int power, int agility, Position position, Field field) {
        this.health = health;
        this.maxHealth = maxHealth;
        this.power = power;
        this.agility = agility;
        this.position = position;
        this.field = field;
    }

    // В классе Character
    protected void moveCharacter() {
        Direction direction = getDirection();
        Position newPosition = switch (direction) {
            case UP -> position.up();
            case DOWN -> position.down();
            case LEFT -> position.left();
            case RIGHT -> position.right();
            case UPLEFT -> new Position(position.x() - 1, position.y() - 1);
            case UPRIGHT -> new Position(position.x() + 1, position.y() - 1);
            case DOWNLEFT -> new Position(position.x() - 1, position.y() + 1);
            case DOWNRIGHT -> new Position(position.x() + 1, position.y() + 1);
            default -> {yield position;}
        };
        if (newPosition.equals(position)) return;
        if (Utillity.canMove(newPosition, getField())) {
            this.position = newPosition;
            this.direction = direction;
        }
    }


    public abstract int calculateDamage();

    public abstract double calculateHitChance(Character target);

    public boolean isAlive() {
        return health > 0;
    }

    public void takeDamage(int amount) {
        health -= amount;
        if (health < 0) health = 0;
    }

    public void takeHeal(int amount) {
        health += amount;
        if (health > maxHealth) health = maxHealth;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = Math.min(health, maxHealth);
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public int getAgility() {
        return agility;
    }

    public Field getField() {
        return field;
    }

    public void setField(Field field) {
        this.field = field;
    }
    public Direction getDirection() {
        return direction;
    }

    public Direction setDirection(Direction direction) {
        return this.direction = direction;
    }

    public void setAgility(int agility) {
        this.agility = agility;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }
}
