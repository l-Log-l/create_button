package ai.log.crb;

import ai.log.crb.CRBRegistrate;
import ai.log.crb.item.LinkedRedButtonItem;

import com.tterrag.registrate.util.entry.ItemEntry;

public class CRBItems {

    public static final ItemEntry<LinkedRedButtonItem> LINKED_RED_BUTTON =
            CRBRegistrate.REGISTRATE
                    .item("linked_red_button", LinkedRedButtonItem::new)
                    .properties(p -> p.stacksTo(1))
                    .register();

    public static void register() {}

}