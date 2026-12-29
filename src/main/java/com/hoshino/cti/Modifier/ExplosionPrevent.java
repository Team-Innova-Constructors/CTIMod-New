package com.hoshino.cti.Modifier;

import com.hoshino.cti.Event.CommonLivingHurt;
import net.minecraftforge.event.level.ExplosionEvent;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;

public class ExplosionPrevent extends NoLevelsModifier {
    /**
     * @author firefly
     * <ul><li><h5>具体判定在监听器这边 {@link CommonLivingHurt#PreventExplosionEvent(ExplosionEvent.Start)}</h5></li></ul>
     */
}
