#!/bin/bash
set +e
MC=$1
echo "##### MC $MC"
ls common/build/moddev/artifacts neoforge/build/moddev/artifacts
VAN=$(ls common/build/moddev/artifacts/vanilla-*.jar | grep -v sources | head -1)
NEO=$(ls neoforge/build/moddev/artifacts/neoforge-*.jar | grep -v -e sources -e client-extra | head -1)
LIBS=$(find ~/.gradle/caches/modules-2 -name '*.jar' | grep -E 'authlib|brigadier|datafixerupper|netty-(buffer|common|transport)-4|guava|fastutil|gson' | tr '\n' ':')
CP="$VAN:$LIBS"
FAPI=$(find ~/.gradle/caches -name 'fabric-*.jar' | grep -E 'networking-api-v1|command-api-v2|lifecycle-events-v1|events-interaction|entity-events' | grep -v sources | tr '\n' ':')
echo "FAPI=$FAPI"
p() { echo "=== $1"; javap -cp "$CP" -p "$1" 2>&1 | grep -v -E '^\s*private static final|lambda\$' | head -${2:-200}; }
unzip -l "$VAN" | grep -c 'net/minecraft/client/' 
p net.minecraft.server.network.ServerGamePacketListenerImpl 400 | grep -E 'Creative|Pick|tryPick|player;|=== |hasChannel'
p net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket
p net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket 30
p net.minecraft.server.level.ServerPlayer 600 | grep -E ' tick\(|die\(|sendSystemMessage|displayClientMessage|getInventory|inventoryMenu|connection;|server;|getServer|level\(|=== |isCreative|gameMode|sendOverlayMessage'
p net.minecraft.world.entity.player.Player 600 | grep -E 'inventoryMenu|containerMenu|getInventory|isCreative|displayClientMessage|=== |getAbilities|isSpectator|hasInfiniteMaterials'
p net.minecraft.world.entity.player.Inventory 200 | grep -E 'getContainerSize|getItem\(|=== |getSelected|setItem|removeItem|getNonEquipment|items'
p net.minecraft.world.inventory.AbstractContainerMenu 300 | grep -E 'getCarried|sendAllDataToRemote|broadcastFullState|broadcastChanges|=== |slots;'
p net.minecraft.core.Registry 200 | grep -E 'getKey|getValue|containsKey| get\(|=== |getOptional|keySet|stream|size'
p net.minecraft.core.DefaultedRegistry
p net.minecraft.core.registries.BuiltInRegistries 200 | grep -E ' ITEM;|=== '
p net.minecraft.resources.Identifier 100 | grep -E 'public|=== '
p net.minecraft.world.item.ItemStack 600 | grep -E 'getItem\(|isEmpty|getHoverName|onCraftedBy|getCount|=== |is\(|copy\(\)|EMPTY|getItemName|getDisplayName'
p net.minecraft.world.item.Item 400 | grep -E 'getName|getDescriptionId|=== |getDefaultInstance|builtInRegistryHolder|requiredFeatures|isEnabled'
p net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen 400
p 'net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen$ItemPickerMenu' 80
p net.minecraft.world.item.CreativeModeTab 120
p net.minecraft.world.item.CreativeModeTabs 120 | grep -E 'public|=== '
p net.minecraft.network.protocol.common.custom.CustomPacketPayload 60
p 'net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type' 60
p net.minecraft.network.codec.StreamCodec 80 | grep -E 'public|static|=== '
p net.minecraft.network.codec.ByteBufCodecs 200 | grep -E 'collection|list|STRING_UTF8|VAR_INT|BOOL|=== |Identifier'
p net.minecraft.network.FriendlyByteBuf 400 | grep -E 'Identifier|readCollection|writeCollection|readVarInt|writeVarInt|readUtf|writeUtf|=== '
p net.minecraft.network.chat.Component 100 | grep -E 'static|=== '
p net.minecraft.network.chat.MutableComponent 100 | grep -E 'withStyle|append|=== '
p net.minecraft.world.level.storage.LevelResource 40
p net.minecraft.server.MinecraftServer 600 | grep -E 'getWorldPath|getPlayerList|=== |getTickCount'
p net.minecraft.server.players.PlayerList 300 | grep -E 'getPlayers|getPlayer\(|=== '
p net.minecraft.client.Minecraft 600 | grep -E 'getInstance|screen;|player;|=== |execute|getConnection|level;'
p net.minecraft.commands.CommandSourceStack 300 | grep -E 'getPlayerOrException|sendSuccess|sendFailure|getServer|permission|Permission|=== |getPlayer\('
p net.minecraft.commands.Commands 200 | grep -E 'literal|argument|hasPermission|=== |LEVEL|PERM'
p net.minecraft.commands.arguments.IdentifierArgument 40
p net.minecraft.commands.arguments.ResourceLocationArgument 40
p net.minecraft.commands.arguments.EntityArgument 60 | grep -E 'static|=== '
p net.minecraft.commands.arguments.item.ItemArgument 40
p net.minecraft.commands.SharedSuggestionProvider 80 | grep -E 'suggestResource|=== '
p net.minecraft.server.permissions.Permissions 60
p net.minecraft.server.permissions.PermissionSet 60
p net.minecraft.world.inventory.ResultSlot 60
p net.minecraft.world.entity.LivingEntity 900 | grep -E ' die\(|=== '
p net.minecraft.world.level.GameRules 60 | grep -E 'register|=== |KEEP_INVENTORY'
p net.minecraft.world.level.gamerules.GameRules 60 | grep -E 'register|=== |KEEP_INVENTORY'
p net.minecraft.client.gui.GuiGraphics 300 | grep -E 'drawString|text\(|=== '
p net.minecraft.client.gui.GuiGraphicsExtractor 300 | grep -E 'drawString|text\(|=== '
p net.minecraft.client.gui.screens.inventory.AbstractContainerScreen 300 | grep -E 'renderLabels|extractLabels|font|imageWidth|leftPos|=== |titleLabel|renderBg|extract'
echo "##### FABRIC"
CPF="$CP:$FAPI"
q() { echo "=== $1"; javap -cp "$CPF" "$1" 2>&1 | head -${2:-80}; }
q net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
q net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
q net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
q 'net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking$PlayPayloadHandler'
q 'net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking$Context'
q net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
q 'net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents$Disconnect'
q net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
q 'net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents$Join'
q net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
q net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
q 'net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents$AfterRespawn'
q net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
echo "##### NEOFORGE $NEO"
CPN="$NEO:$LIBS:$(find ~/.gradle/caches/modules-2 -name '*.jar' | grep -E 'net.neoforged|bus|fml' | grep -v sources | tr '\n' ':')"
r() { echo "=== $1"; javap -cp "$CPN" "$1" 2>&1 | head -${2:-80}; }
r net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
r net.neoforged.neoforge.network.registration.PayloadRegistrar
r net.neoforged.neoforge.network.PacketDistributor
r net.neoforged.neoforge.network.handling.IPayloadContext
r net.neoforged.neoforge.network.handling.IPayloadHandler
r net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent
r 'net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent$LoggingOut'
r net.neoforged.fml.common.Mod
r net.neoforged.fml.loading.FMLEnvironment
r net.neoforged.api.distmarker.Dist
r net.neoforged.neoforge.event.entity.player.PlayerEvent 120 | grep -E 'class|=== '
r 'net.neoforged.neoforge.event.entity.player.PlayerEvent$PlayerRespawnEvent'
r net.neoforged.neoforge.event.RegisterCommandsEvent
javap -cp "$CPN" -p net.minecraft.server.network.ServerGamePacketListenerImpl | grep -iE 'channel|=== '
javap -cp "$CPN" -p net.minecraft.server.network.ServerCommonPacketListenerImpl | grep -iE 'channel'
echo "##### DONE"
