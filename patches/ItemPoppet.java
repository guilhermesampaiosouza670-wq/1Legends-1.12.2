package br.com.voodoo1122.item;

import br.com.voodoo1122.VoodooPoppets;
import br.com.voodoo1122.effect.PoppetEffect;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.List;

public class ItemPoppet extends Item {
    public ItemPoppet() {
        setRegistryName(VoodooPoppets.MODID, "poppet");
        setUnlocalizedName(VoodooPoppets.MODID + ".poppet");
        setHasSubtypes(true);
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.MISC);
    }
    @Override public int getMetadata(int damage) { return Math.max(0, Math.min(39, damage)); }
    @Override public String getUnlocalizedName(ItemStack stack) { return "item." + VoodooPoppets.MODID + ".poppet_" + String.format("%02d", getMetadata(stack.getMetadata())); }
    @Override public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) for (int i=0;i<40;i++) items.add(new ItemStack(this,1,i));
    }
    @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        ItemStack kit = player.getHeldItem(hand == EnumHand.MAIN_HAND ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND);
        if (!world.isRemote && kit.hasTagCompound() && kit.getTagCompound().hasKey("Taglock")) {
            net.minecraft.nbt.NBTTagCompound tag = kit.getTagCompound().getCompoundTag("Taglock");
            if (tag.hasUniqueId("voodoo_target")) {
                stack.getOrCreateSubCompound("VoodooPoppet").setUniqueId("owner", tag.getUniqueId("voodoo_target"));
                player.sendMessage(new net.minecraft.util.text.TextComponentString("Boneco vinculado a " + tag.getString("voodoo_name") + "."));
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            }
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }
    @SideOnly(Side.CLIENT)
    @Override public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        PoppetEffect effect = PoppetEffect.byMeta(stack.getMetadata());
        tooltip.add(TextFormatting.GRAY + effect.description);
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("VoodooPoppet")) {
            net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound().getCompoundTag("VoodooPoppet");
            if (tag.hasUniqueId("owner")) tooltip.add(TextFormatting.DARK_PURPLE + "Vinculado a um alvo.");
        } else tooltip.add(TextFormatting.DARK_GRAY + "Sem vínculo — use o Kit de Vínculo.");
    }
}
