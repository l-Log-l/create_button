package ai.log.crb;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;

import net.createmod.catnip.lang.FontHelper;

public class CRBRegistrate {

    public static final CreateRegistrate REGISTRATE =
            CreateRegistrate.create(CreateRedButton.MODID)
                    .defaultCreativeTab(CRBCreativeTabs.key())
                    .setTooltipModifierFactory(item ->
                            new ItemDescription.Modifier(
                                    item,
                                    FontHelper.Palette.STANDARD_CREATE));

}