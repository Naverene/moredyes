package net.neverandy.moredyes.entity;

import net.minecraft.entity.EntityList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.neverandy.moredyes.item.MDItem;
import net.neverandy.moredyes.reference.Reference;

/** Registers the dyed boat entity (see EntityDyedBoat), when the config keeps boats. */
@EventBusSubscriber(modid=Reference.MOD_ID)
public final class DyedBoats
{
	private DyedBoats() {}

	@SubscribeEvent
	public static void onEntityRegister(RegistryEvent.Register<EntityEntry> event)
	{
		if(MDItem.boat==null)
		{
			return;
		}
		// Tracked like the vanilla boat (see EntityTracker): 80 blocks, every 3 ticks, with its speed.
		event.getRegistry().register(EntityEntryBuilder.create().entity(EntityDyedBoat.class)
				.id(new ResourceLocation(Reference.MOD_ID,"dyed_boat"),0).name(Reference.MOD_ID+".dyed_boat").tracker(80,3,true).build());
	}
}
