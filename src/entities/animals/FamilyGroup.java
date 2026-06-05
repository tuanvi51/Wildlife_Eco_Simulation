package entities.animals;

import entities.Entity;
import geometry.Vector2;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class FamilyGroup {
    private final String id;
    private final List<Animal> members = new CopyOnWriteArrayList<>();
    private boolean active = true;

    public FamilyGroup(String id) {
        this.id = id;
    }

    public String getId() { return id; }
    public boolean isActive() { return active; }
    public List<Animal> getMembers() { return Collections.unmodifiableList(members); }

    public Animal getLeader() {
        for (Animal member : members) {
            if (member != null && member.isAlive() && !member.isJuvenile()) {
                return member;
            }
        }
        for (Animal member : members) {
            if (member != null && member.isAlive()) {
                return member;
            }
        }
        return null;
    }

    public boolean isLeader(Animal animal) {
        return animal != null && animal == getLeader();
    }

    public void alertAttacker(Entity attacker) {
        if (attacker == null || !attacker.isAlive() || !active) return;
        Animal leader = getLeader();
        if (leader != null && leader.isAlive() && leader.getLastAttacker() == null) {
            leader.rememberAttacker(attacker);
        }
    }

    public void addMember(Animal animal) {
        if (animal == null || members.contains(animal)) return;
        members.add(animal);
        animal.setFamilyGroup(this);
    }

    public Vector2 getCenter() {
        double x = 0;
        double y = 0;
        int count = 0;
        for (Animal member : members) {
            if (member == null || !member.isAlive()) continue;
            x += member.getPosition().getX();
            y += member.getPosition().getY();
            count++;
        }
        return count == 0 ? new Vector2(0, 0) : new Vector2(x / count, y / count);
    }

    public double getHighestHunger() {
        double highest = 0;
        for (Animal member : members) {
            if (member != null && member.isAlive()) {
                highest = Math.max(highest, member.getIndividualHunger());
            }
        }
        return highest;
    }

    public double getHighestThirst() {
        double highest = 0;
        for (Animal member : members) {
            if (member != null && member.isAlive()) {
                highest = Math.max(highest, member.getIndividualThirst());
            }
        }
        return highest;
    }

    public double getTotalAttackDamage() {
        double total = 0;
        for (Animal member : members) {
            if (member != null && member.isAlive()) {
                total += member.getAttackDamage();
            }
        }
        return total;
    }

    public double getTotalCombatStrength() {
        double total = 0;
        for (Animal member : members) {
            if (member != null && member.isAlive()) {
                total += member.getCombatStrength();
            }
        }
        return total;
    }

    public void shareFood(double amount) {
        if (amount <= 0) return;
        for (Animal member : members) {
            if (member != null && member.isAlive()) {
                member.reduceHungerFromFamily(amount);
                if (member.isJuvenile()) {
                    member.receiveFamilyFood(amount);
                }
            }
        }
    }

    public void shareWater(double amount) {
        if (amount <= 0) return;
        for (Animal member : members) {
            if (member != null && member.isAlive()) {
                member.reduceThirstFromFamily(amount);
                if (member.isJuvenile()) {
                    member.receiveFamilyWater(amount);
                }
            }
        }
    }

    public void synchronizeMembersFromLeader() {
        Animal leader = getLeader();
        if (leader == null) return;

        for (Animal member : members) {
            if (member == null || member == leader || !member.isAlive()) continue;
            member.synchronizeFamilyStatsFrom(leader);
        }
    }

    public void update() {
        members.removeIf(member -> member == null || !member.isAlive());

        boolean hasJuvenile = false;
        for (Animal member : members) {
            if (member.isJuvenile()) {
                hasJuvenile = true;
                break;
            }
        }

        if (!hasJuvenile || members.size() <= 1) {
            dissolve();
        }
    }

    public void dissolve() {
        if (!active) return;
        active = false;
        for (Animal member : new ArrayList<>(members)) {
            if (member != null) {
                member.setFamilyGroup(null);
            }
        }
        members.clear();
    }
}
