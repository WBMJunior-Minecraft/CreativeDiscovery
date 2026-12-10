#!/bin/bash
set +e
MC=$1
echo "##### MC $MC"
VAN=$(ls common/build/moddev/artifacts/vanilla-*.jar | grep -v sources | head -1)
LIBS=$(find ~/.gradle/caches/modules-2 -name '*.jar' | grep -E 'authlib|brigadier|datafixerupper|netty-(buffer|common|transport)-4|guava|fastutil|gson|joml' | tr '\n' ':')
CP="$VAN:$LIBS"
# m CLASS METHOD... : print bytecode of named methods
m() { C=$1; shift; for M in "$@"; do echo "=== $C#$M"; javap -cp "$CP" -p -c "$C" 2>&1 | awk -v m="$M" '
  /^  [a-z].*\(.*\).*;$/ || /^  [a-z].*\(.*\).*throws.*;$/ || /^  [A-Za-z].*\);$/ { show = (index($0, " " m "(") > 0) }
  show' | grep -vE '^\s+[0-9]+: (aload|iload|astore|istore|dup|pop|iconst|return|ireturn|areturn|goto|ifeq|ifne|ifnull|ifnonnull)\b' | head -60; done; }
f() { echo "=== $1 fields"; javap -cp "$CP" -p "$1" 2>&1 | grep -vE '\(' | head -40; }
f net.minecraft.world.entity.player.Abilities
m net.minecraft.world.level.GameType updatePlayerAbilities
m net.minecraft.world.entity.player.Player canBeSeenAsEnemy isInvulnerableTo causeFoodExhaustion causeFallDamage isAlwaysTargetable hurtServer
m net.minecraft.server.level.ServerPlayer isInvulnerableTo hurtServer die onUpdateAbilities isCreative setGameMode
m net.minecraft.world.entity.LivingEntity canBeSeenAsEnemy canBeSeenByAnyone
m net.minecraft.world.food.FoodData tick
f net.minecraft.world.entity.EntitySelector
m net.minecraft.client.multiplayer.MultiPlayerGameMode canHurtPlayer
D=$(mktemp -d); (cd $D && unzip -q "$OLDPWD/$VAN" 'net/minecraft/*' 2>/dev/null)
echo "=== classes using canHurtPlayer"; grep -rl canHurtPlayer $D | sed "s|$D/||" | head -20
echo "=== classes using NO_CREATIVE_OR_SPECTATOR"; grep -rl NO_CREATIVE_OR_SPECTATOR $D | sed "s|$D/||" | head -40
echo "=== classes using canBeSeenAsEnemy"; grep -rl canBeSeenAsEnemy $D | sed "s|$D/||" | head -40
for C in $(grep -rl canHurtPlayer $D/net/minecraft/client | sed "s|$D/||;s|\.class$||;s|/|.|g"); do echo "=== $C methods calling canHurtPlayer"; javap -cp "$CP" -p -c "$C" | awk '/^  [a-zA-Z].*\(.*\);$/{h=$0} /canHurtPlayer/{print h}' | sort -u; done
echo "##### DONE"
