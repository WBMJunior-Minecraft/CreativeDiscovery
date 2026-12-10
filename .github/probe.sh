#!/bin/bash
set +e
MC=$1
echo "##### MC $MC"
ls neoforge/build/moddev/artifacts
NEO=$(ls neoforge/build/moddev/artifacts/*.jar | grep -v -e sources -e client-extra -e vanilla | head -1)
echo "NEO=$NEO"
D=$(mktemp -d); (cd $D && unzip -q "$OLDPWD/$NEO" 'net/minecraft/world/entity/player/Player.class' 'net/minecraft/world/entity/LivingEntity.class')
for C in Player LivingEntity; do echo "=== $C fall"; javap -p -c $D/net/minecraft/world/entity/*/$C.class 2>/dev/null | awk '/^  [a-zA-Z].*\(.*\);$/{h=$0} /mayfly|causeFallDamage|FlyableFall|onLivingFall/{print h " :: " $0}' | cut -c1-220 | sort -u; done
javap -p -c $D/net/minecraft/world/entity/player/Player.class | grep -n "causeFallDamage" 
echo "##### DONE"
