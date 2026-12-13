package com.example.flamearrow;

import org.bukkit.Location;
import org.bukkit.Tag;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public class FlameArrowPlugin extends JavaPlugin implements Listener {

    private static final String ARROW_TAG = "flame_sword_hidden_arrow";

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("FlameArrowSword 已成功載入！");
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onSwordHit(EntityDamageByEntityEvent event) {
        // 確認攻擊者是玩家，且受擊者是生物/玩家
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof LivingEntity target)) return;

        // 確認玩家主手拿的是「劍」（包含木劍、石劍、鐵劍、金劍、鑽石劍、獄髓劍等）
        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        if (!Tag.ITEMS_SWORDS.isTagged(weapon.getType())) return;

        // 計算目標頭頂上方的位置（身高 + 1.5 格）
        Location spawnLoc = target.getLocation().add(0, target.getHeight() + 1.5, 0);

        // 在該位置生成箭矢並設定屬性
        target.getWorld().spawn(spawnLoc, Arrow.class, arrow -> {
            arrow.setShooter(attacker);                   // 歸屬為攻擊者（擊殺算在玩家頭上）
            arrow.setDamage(50.0);                        // 基礎傷害設為 50
            arrow.setFireTicks(200);                      // 箭矢燃燒（命中會點燃目標）
            arrow.setVisibleByDefault(false);             // 隱形（所有玩家皆看不到箭矢實體）
            arrow.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED); // 禁止撿取
            arrow.setVelocity(new Vector(0, -1.5, 0));    // 垂直向下高速射擊
            arrow.addScoreboardTag(ARROW_TAG);            // 加上標記方便後續清理
        });
    }

    // 箭矢擊中目標或方塊後立即移除，避免殘留在地上
    @EventHandler
    public void onArrowHit(ProjectileHitEvent event) {
        if (event.getEntity() instanceof Arrow arrow && arrow.getScoreboardTags().contains(ARROW_TAG)) {
            arrow.remove();
        }
    }
}
