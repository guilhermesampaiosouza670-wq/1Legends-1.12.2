package br.com.voodoo1122.item;

import br.com.voodoo1122.VoodooPoppets;
import br.com.voodoo1122.init.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

public class ItemTaglockKit extends Item {
    public ItemTaglockKit() {
        setRegistryName(VoodooPoppets.MODID, "taglock_kit");
        setTranslationKey(VoodooPoppets.MODID + ".taglock_kit");
        setMaxStackSize(1);
        setMaxDamage(64);
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.MISC);
    }
    @Override public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (!player.world.isRemote) {
            stack.getOrCreateSubCompound("Taglock").setUniqueId("voodoo_target", target.getUniqueID());
            stack.getTagCompound().getCompoundTag("Taglock").setString("voodoo_name", target.getName());
            stack.damageItem(1, player);
            player.sendMessage(new TextComponentString("Vínculo capturado: " + target.getName() + ". Agache e clique com o kit enquanto segura um boneco na outra mão."));
        }
        return true;
    }
    @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack kit = player.getHeldItem(hand);
        ItemStack other = player.getHeldItem(hand == EnumHand.MAIN_HAND ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND);
        if (!world.isRemote && other.getItem() == ModItems.POPPET && kit.hasTagCompound() && kit.getTagCompound().hasKey("Taglock")) {
            net.minecraft.nbt.NBTTagCompound tag = kit.getTagCompound().getCompoundTag("Taglock");
            if (tag.hasUniqueId("voodoo_target")) {
                other.getOrCreateSubCompound("VoodooPoppet").setUniqueId("owner", tag.getUniqueId("voodoo_target"));
                player.sendMessage(new TextComponentString("Boneco vinculado a " + tag.getString("voodoo_name") + "."));
                return new ActionResult<>(EnumActionResult.SUCCESS, kit);
            }
        }
        return new ActionResult<>(EnumActionResult.PASS, kit);
    }
}
