# Mid-Air Aim (Fabric, MC 1.21.11, client-side)

Build:  gradle wrapper --gradle-version 8.14   (once)   then   ./gradlew build
Jar:    build/libs/midairaim-1.0.0.jar  -> put in .minecraft/mods with Fabric API.

Commands: /midairaim on|off|toggle|status
          /midairaim range <3-64>
          /midairaim sensitivity <0.05-1.0>   (1.0 = instant)
          /midairaim target players|mobs|all
          /midairaim los        (toggle line-of-sight requirement)
          /midairaim aimpoint   (toggle eyes / body center)
Key: H toggles (rebind in Controls). Config: config/midairaim.json
