package com.hoshino.cti.Blocks.AEParts;

import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.items.parts.PartModels;
import appeng.parts.p2p.CapabilityP2PTunnelPart;
import appeng.parts.p2p.P2PModels;
import com.hoshino.cti.Capabilitiess.IElectronAcceptor;
import com.hoshino.cti.Capabilitiess.ctiCapabilities;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * 电子P2P隧道:长距离传输IElectronAcceptor能力(隶属于Applied Energistics 2的P2P隧道体系)
 * 输入端将接受的电子依次分发给各输出端相邻的电子接受者
 */
public class ElectronP2PTunnelPart extends CapabilityP2PTunnelPart<ElectronP2PTunnelPart, IElectronAcceptor> {
    /** 复用AE2能量P2P隧道的正面模型(后续可替换为专属贴图) */
    private static final P2PModels MODELS = new P2PModels(new ResourceLocation("ae2", "part/p2p_tunnel_electron"));
    private static final IElectronAcceptor NULL_ACCEPTOR = (count, simulate) -> 0;

    @PartModels
    public static List<IPartModel> getModels() {
        return MODELS.getModels();
    }

    public ElectronP2PTunnelPart(IPartItem<?> partItem) {
        super(partItem, ctiCapabilities.ELECTRON_ACCEPTOR);
        inputHandler = new InputElectronAcceptor();
        outputHandler = new OutputElectronAcceptor();
        emptyHandler = NULL_ACCEPTOR;
    }

    @Override
    public IPartModel getStaticModels() {
        return MODELS.getModel(this.isPowered(), this.isActive());
    }

    /** 输入端:把接受的电子依次分发给所有输出端相邻的电子接受者 */
    private class InputElectronAcceptor implements IElectronAcceptor {
        @Override
        public int acceptElectrons(int count, boolean simulate) {
            if (count <= 0) {
                return 0;
            }
            int total = 0;
            for (ElectronP2PTunnelPart target : ElectronP2PTunnelPart.this.getOutputs()) {
                try (CapabilityGuard guard = target.getAdjacentCapability()) {
                    total += guard.get().acceptElectrons(count - total, simulate);
                    if (total >= count) {
                        break;
                    }
                }
            }
            return total;
        }
    }

    /** 输出端:转发给输入端相邻的电子接受者 */
    private class OutputElectronAcceptor implements IElectronAcceptor {
        @Override
        public int acceptElectrons(int count, boolean simulate) {
            try (CapabilityGuard input = getInputCapability()) {
                return input.get().acceptElectrons(count, simulate);
            }
        }
    }
}
