package s21.domain.entity.Items;

import s21.domain.entity.Player;
import s21.domain.entity.Position;

public class Weapon extends Item {

    public enum WeaponType {
        DAGGER("Кинжал", 1),
        CLUB("Дубина", 2),
        BOW("Лук", 2),
        SWORD("Меч", 3),
        AXE("Топор", 5);


        private final String weaponName;
        private final int powerBonus;

        WeaponType(String weaponName, int powerBonus) {
            this.weaponName = weaponName;
            this.powerBonus = powerBonus;
        }

        public String getWeaponName() { return weaponName; }
        public int getPowerBonus() { return powerBonus; }
    }

    private WeaponType weaponType;
    private int powerBonus;

    public Weapon(WeaponType weaponType, Position position) {
        super(ItemType.WEAPON, 0, position);
        this.weaponType = weaponType;
        this.powerBonus = weaponType.getPowerBonus();
    }

    // Для обратной совместимости
//    public Weapon(int powerBonus, Position position) {
//        super(ItemType.WEAPON, 0, position);
//        this.powerBonus = powerBonus;
//        this.weaponType = WeaponType.DAGGER;
//    }

    @Override
    public void useItem(Player player) {
       player.setCurrentWeapon(this);
    }

    public WeaponType getWeaponType() {
        return weaponType;
    }

    public int getPowerBonus() {
        return powerBonus;
    }

    @Override
    public String getDisplayName() {
        if (weaponType != null) {
            return String.format("%s (+%d силы)", weaponType.getWeaponName(), powerBonus);
        }
        return String.format("Оружие (+%d силы)", powerBonus);
    }
}
