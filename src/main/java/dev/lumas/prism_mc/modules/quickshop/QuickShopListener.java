package dev.lumas.prism_mc.modules.quickshop;

import com.ghostchu.quickshop.api.event.Phase;
import com.ghostchu.quickshop.api.event.economy.ShopSuccessPurchaseEvent;
import com.ghostchu.quickshop.api.event.management.ShopCreateEvent;
import com.ghostchu.quickshop.api.event.management.ShopDeleteEvent;
import com.ghostchu.quickshop.api.event.settings.type.ShopItemEvent;
import com.ghostchu.quickshop.api.event.settings.type.ShopOwnerEvent;
import com.ghostchu.quickshop.api.event.settings.type.ShopPriceEvent;
import com.ghostchu.quickshop.api.event.settings.type.ShopTypeEnhancedEvent;
import com.ghostchu.quickshop.api.event.settings.type.ShopUnlimitedEvent;
import com.ghostchu.quickshop.api.obj.QUser;
import com.ghostchu.quickshop.api.shop.IShopType;
import com.ghostchu.quickshop.api.shop.Shop;
import dev.lumas.prism_mc.prism.PrismService;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.prism_mc.prism.api.actions.Action;
import org.prism_mc.prism.api.actions.types.ActionResultType;
import org.prism_mc.prism.api.actions.types.ActionType;
import org.prism_mc.prism.paper.api.activities.PaperActivity;

final class QuickShopListener implements Listener {

    private static final String UNKNOWN_CAUSE = "quickshop";
    private static final int MAX_QUANTITY = Short.MAX_VALUE;

    private final PrismService prism;
    private final ActionType createAction;
    private final ActionType deleteAction;
    private final ActionType buyAction;
    private final ActionType sellAction;
    private final ActionType priceAction;
    private final ActionType ownerAction;
    private final ActionType itemAction;
    private final ActionType typeAction;
    private final ActionType unlimitedAction;

    QuickShopListener(PrismService prism) {
        this.prism = prism;
        this.createAction = prism.genericAction("quickshop-create", "created");
        this.deleteAction = prism.genericAction("quickshop-delete", "removed");
        this.buyAction = prism.itemAction("quickshop-buy", ActionResultType.NONE, false, "bought");
        this.sellAction = prism.itemAction("quickshop-sell", ActionResultType.NONE, false, "sold");
        this.priceAction = prism.genericAction("quickshop-price", "repriced");
        this.ownerAction = prism.genericAction("quickshop-owner", "transferred");
        this.itemAction = prism.genericAction("quickshop-item", "changed item of");
        this.typeAction = prism.genericAction("quickshop-type", "changed mode of");
        this.unlimitedAction = prism.genericAction("quickshop-unlimited", "toggled unlimited on");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShopCreate(ShopCreateEvent event) {
        if (!event.isPhase(Phase.MAIN)) {
            return;
        }
        Shop shop = event.shop().orElse(null);
        if (shop == null) {
            return;
        }

        Object cause = cause(event.user());
        recordGeneric(createAction, describe(shop), event.location(), cause);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShopDelete(ShopDeleteEvent event) {
        if (!event.isPhase(Phase.POST) || event.memory()) {
            return;
        }
        Shop shop = event.shop().orElse(null);
        if (shop == null) {
            return;
        }

        recordGeneric(deleteAction, describe(shop), shop.getLocation(), actor());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onShopPurchase(ShopSuccessPurchaseEvent event) {
        Shop shop = event.getShop();
        ActionType type = shop.isBuying() ? sellAction : buyAction;
        String direction = shop.isBuying() ? "to " : "from ";

        ItemStack item = shop.getItem();
        int quantity = Math.max(1, Math.min(event.getAmount(), MAX_QUANTITY));

        String descriptor = itemName(item) + " for " + money(event.getBalanceWithoutTax());
        if (event.getTax() != 0D) {
            descriptor += " (tax " + money(event.getTax()) + ")";
        }
        descriptor += " " + direction + ownerName(shop.getOwner());

        Action action = prism.actionFactory().createItemAction(type, item.asQuantity(quantity), quantity, descriptor);
        record(action, shop.getLocation(), cause(event.getPurchaser()));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onShopPrice(ShopPriceEvent event) {
        if (!event.isPhase(Phase.POST) || Objects.equals(event.old(), event.updated())) {
            return;
        }
        Shop shop = event.shop();
        String descriptor = label(shop) + ": " + money(event.old()) + " -> " + money(event.updated());
        recordGeneric(priceAction, descriptor, shop.getLocation(), actor());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onShopOwner(ShopOwnerEvent event) {
        if (!event.isPhase(Phase.POST) || Objects.equals(event.old(), event.updated())) {
            return;
        }
        Shop shop = event.shop();
        String descriptor = itemName(shop.getItem()) + " shop: " + ownerName(event.old()) + " -> " + ownerName(event.updated());
        recordGeneric(ownerAction, descriptor, shop.getLocation(), actor());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onShopItem(ShopItemEvent event) {
        if (!event.isPhase(Phase.POST) || Objects.equals(event.old(), event.updated())) {
            return;
        }
        Shop shop = event.shop();
        String descriptor = ownerName(shop.getOwner()) + "'s shop: "
            + itemDescription(event.old()) + " -> " + itemDescription(event.updated());
        recordGeneric(itemAction, descriptor, shop.getLocation(), actor());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onShopType(ShopTypeEnhancedEvent event) {
        if (!event.isPhase(Phase.POST) || Objects.equals(event.old(), event.updated())) {
            return;
        }
        Shop shop = event.shop();
        String descriptor = ownerName(shop.getOwner()) + "'s " + itemName(shop.getItem()) + " shop: "
            + typeName(event.old()) + " -> " + typeName(event.updated());
        recordGeneric(typeAction, descriptor, shop.getLocation(), actor());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onShopUnlimited(ShopUnlimitedEvent event) {
        if (!event.isPhase(Phase.POST) || Objects.equals(event.old(), event.updated())) {
            return;
        }
        Shop shop = event.shop();
        String descriptor = label(shop) + ": " + (Boolean.TRUE.equals(event.updated()) ? "on" : "off");
        recordGeneric(unlimitedAction, descriptor, shop.getLocation(), actor());
    }

    private void recordGeneric(ActionType type, String descriptor, Location location, Object cause) {
        record(prism.actionFactory().createGenericAction(type, descriptor), location, cause);
    }

    private void record(Action action, Location location, Object cause) {
        if (location == null || location.getWorld() == null) {
            return;
        }

        prism.record(PaperActivity.builder()
            .action(action)
            .location(location)
            .cause(cause)
            .build());
    }

    // prism attributes a Player cause to that player; anything else is stored as plain text
    private static Object actor() {
        UUID uuid = ShopActors.current();
        return uuid == null ? UNKNOWN_CAUSE : cause(uuid);
    }

    private static Object cause(QUser user) {
        if (user == null) {
            return UNKNOWN_CAUSE;
        }
        Player online = user.getBukkitPlayer().orElse(null);
        if (online != null) {
            return online;
        }
        return ownerName(user);
    }

    private static Object cause(UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            return online;
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
        return offline.getName() != null ? offline.getName() : uuid.toString();
    }

    private static String describe(Shop shop) {
        return ownerName(shop.getOwner()) + "'s shop " + mode(shop) + " " + itemDescription(shop.getItem())
            + " for " + money(shop.getPrice()) + (shop.isUnlimited() ? " (unlimited)" : "");
    }

    private static String label(Shop shop) {
        return ownerName(shop.getOwner()) + "'s " + itemName(shop.getItem()) + " shop";
    }

    private static String mode(Shop shop) {
        if (shop.isSelling()) {
            return "selling";
        }
        if (shop.isBuying()) {
            return "buying";
        }
        return typeName(shop.shopType());
    }

    private static String typeName(IShopType type) {
        return type == null ? "unknown" : type.identifier().toLowerCase(Locale.ROOT);
    }

    private static String ownerName(QUser user) {
        if (user == null) {
            return "unknown";
        }
        return user.getUsernameOptional().orElseGet(user::getDisplay);
    }

    private static String itemDescription(ItemStack item) {
        if (item == null) {
            return "nothing";
        }
        return item.getAmount() + " " + itemName(item);
    }

    private static String itemName(ItemStack item) {
        if (item == null) {
            return "nothing";
        }
        return item.getType().getKey().getKey().replace('_', ' ');
    }

    private static String money(Double amount) {
        return amount == null ? "?" : String.format(Locale.ROOT, "%.2f", amount);
    }
}
