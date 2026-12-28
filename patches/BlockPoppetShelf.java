package br.com.voodoo1122.block;

import br.com.voodoo1122.VoodooPoppets;
import br.com.voodoo1122.init.ModItems;
import br.com.voodoo1122.tile.TilePoppetShelf;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockPoppetShelf extends Block {
    public BlockPoppetShelf() {
        super(Material.WOOD);
        setRegistryName(VoodooPoppets.MODID, "poppet_shelf");
        setTranslationKey(VoodooPoppets.MODID + ".poppet_shelf");
        setHardness(2.0F);
        setResistance(3.0F);
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.DECORATIONS);
    }
    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TilePoppetShelf(); }
    @Override public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        TileEntity te = world.getTileEntity(pos);
        if (!(te instanceof TilePoppetShelf)) return false;
        TilePoppetShelf shelf = (TilePoppetShelf) te;
        ItemStack held = player.getHeldItem(hand);
        if (held.getItem() == ModItems.POPPET) {
            for (int i=0;i<shelf.getSizeInventory();i++) if (shelf.getStackInSlot(i).isEmpty()) {
                ItemStack one = held.copy(); one.setCount(1); shelf.setInventorySlotContents(i, one); held.shrink(1); shelf.markDirty(); return true;
            }
            return true;
        }
        if (held.isEmpty()) {
            for (int i=0;i<shelf.getSizeInventory();i++) if (!shelf.getStackInSlot(i).isEmpty()) {
                ItemStack taken = shelf.removeStackFromSlot(i);
                if (!player.addItemStackToInventory(taken)) player.dropItem(taken, false);
                shelf.markDirty(); return true;
            }
        }
        return true;
    }
    @Override public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TilePoppetShelf) {
            TilePoppetShelf shelf = (TilePoppetShelf) te;
            for(int i=0;i<shelf.getSizeInventory();i++) { ItemStack s=shelf.removeStackFromSlot(i); if(!s.isEmpty()) spawnAsEntity(world,pos,s); }
        }
        super.breakBlock(world,pos,state);
    }
}
