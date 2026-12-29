# 🪑 StonesitSMP – Folia-26.2 Sit-, Pose- & PlayerSit-Plugin

Willkommen in der offiziellen Dokumentation für **StonesitSMP** (Version 1.4.3).  
StonesitSMP ist das aus **ZtoneSMP** ausgelagerte, vollständig **Folia-26.2-native** Sit-, Lay-, LegsUp-, Spin- und PlayerSit-Plugin (Java 25, `folia-supported: true`).

---

## 📑 Inhaltsverzeichnis
1. [Übersicht & Features](#-übersicht--features)
2. [Befehle & Berechtigungen](#1-befehle--berechtigungen)
3. [Folia-26.2-Architektur & Integrationen](#2-folia-262-architektur--integrationen)
4. [Konfiguration](#3-konfiguration)
5. [Kompilierung & Entwicklung](#4-kompilierung--entwicklung)
6. [Changelog v1.0.0](#5-changelog-v100)
7. [Changelog v1.1.0](#6-changelog-v110)
8. [Changelog v1.1.1](#7-changelog-v111)
9. [Changelog v1.1.2](#8-changelog-v112)
10. [Changelog v1.1.3](#changelog-v113)
11. [Changelog v1.2.0](#changelog-v120)
12. [Changelog v1.2.1](#changelog-v121)
13. [Changelog v1.2.2](#changelog-v122)
14. [Changelog v1.3.0](#changelog-v130)
15. [Changelog v1.4.0](#changelog-v140)
16. [Changelog v1.4.1](#changelog-v141)
17. [Changelog v1.4.2](#changelog-v142)
18. [Changelog v1.4.3](#changelog-v143)

---

## 🧩 Übersicht & Features

* **Block-Sitzen (`/sit` & Rechtsklick):** Sitzen auf Treppen, Stufen, Teppichen sowie beliebigen Blöcken per `/sit` (`/gsit`, `/stonesit`).
* **Posen (`/lay`, `/legsup`, `/spin`):** Hinlegen (inkl. optionalem Nacht-Skip ohne Respawn-Punkt und geradem Blick nach oben), Beine hochlegen sowie 360°-Spin-Animation.
* **PlayerSit & EntitySit:** Auf andere Spieler (stapelbar) oder Entities setzen, inkl. Admin-Schutz vor Sneak-Abwurf & Kicken (`stonesit.bypass.sneakeject`, `stonesit.bypass.kick`, `stonesit.bypass.onsit`).
* **100% Folia-26.2-nativ:** Keine `BukkitScheduler`-Aufrufe – nutzt `GlobalRegionScheduler`, `EntityScheduler`, `teleportAsync` und region-lokales `getNearbyPlayers(range)`.

---

## 1. Befehle & Berechtigungen

| Befehl | Aliase | Beschreibung | Berechtigung |
| :--- | :--- | :--- | :--- |
| `/sit` | `/gsit`, `/stonesit` | Setzt dich auf den aktuellen Block | `stonesit.sit` |
| `/lay` | `/glay`, `/layback`, `/glayback` | Legt dich auf den aktuellen Block | `stonesit.lay` |
| `/legsup` | `/glegsup` | Legt dich mit angewinkelten Beinen hin | `stonesit.legsup` |
| `/spin` | `/gspin`, `/stonespin` | Startet eine 360°-Spin-Animation | `stonesit.spin` |
| `/crawl` | `/gcrawl`, `/stonecrawl` | Lässt dich am Boden kriechen (1-Block-Tunnel) | `stonesit.crawl` |
| `/stonesitreload` | `/gsitreload` | Lädt `config.yml` neu | `stonesit.reload` |

---

## 2. Folia-26.2-Architektur & Integrationen

* **Threading:** Pose-Ticks über `GlobalRegionScheduler` + per-Player `EntityScheduler`, Dismount-/Entity-Removals über `EntityScheduler`, Teleports via `teleportAsync`, `ConcurrentHashMap`-Collections.
* **WorldGuard (optional, `softdepend`):** Registriert die Custom-Flag `sit` (`/rg flag <region> sit allow|deny`).
* **PlaceholderAPI (optional, `softdepend`):** Registriert `%stonesit_...%` und `%gsit_...%`.

---

## 3. Konfiguration

*Konfigurationsdatei:* `plugins/StonesitSMP/config.yml`  
Alle Nachrichten werden automatisch in SmallCaps formatiert.

---

## 4. Kompilierung & Entwicklung

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.3"
.\gradlew.bat build --no-daemon
```
Die fertige JAR liegt unter `build/libs/StonesitSMP-1.4.2.jar`.

---

## 5. Changelog v1.0.0

### 🚀 Eigenständiges Folia-26.2-Release (aus ZtoneSMP extrahiert)
* **Auslagerung aus ZtoneSMP:** Das komplette Folia-26.2-StoneSit-Modul wurde als eigenständiges Plugin (`de.Z7534.stonesitsmp.StonesitSMP`) extrahiert.
* **Folia-Optimierungen & `/lay`-Fix:** Enthält region-lokales `getNearbyPlayers` sowie den `/lay`-Kopf-Fix (Kopf schaut stets sauber gerade nach oben).

---

## 6. Changelog v1.1.0

### 🔔 Folia-nativer GitHub-Update-Checker
* **Versionierung:** Plugin auf Version `1.1.0` (`+0.1.0` Minor) angehoben.
* **Automatischer GitHub-Update-Checker (Folia):** Prüft beim Start über `AsyncScheduler` auf neue Releases (`Z7534/StonesitSMP`) und benachrichtigt Admins (`stonesit.admin`) per `EntityScheduler`.
* **Automatisches Config-Update:** `ConfigUtil.loadAndSync` ergänzt fehlende Optionen in `config.yml` automatisch bei jedem Start & Reload.

---

## 7. Changelog v1.1.1

### 🧹 Folia-Concurrency- & Leak-Fixes
* **Versionierung:** Plugin auf Version `1.1.1` (`+0.0.1` Patch) angehoben.
* **Folia-Task- & Thread-Safety (`SitManager`, `SitListener`, `StoneSitPose`):** `poseTickTask` & `playerSitBanTask` synchronisiert (keine doppelten Dauer-Tasks), `blockSeats`/`blockPoses` auf `ConcurrentHashMap.newKeySet()` + atomares `compute(...)` umgestellt, `onSitBlockedMsgCooldown` auf `ConcurrentHashMap`, `layTicks` `volatile`, und `handleCarrierTeleport` bereinigt Teleport-Guards erst im `teleportAsync(...).whenComplete(...)`-Callback.
* **Pose- & HttpClient-Fix:** Bestehende Posen werden in `createPose` sauber entfernt; `HttpClient` in `GitHubUpdateChecker` schließt via `try-with-resources`.

---

## 8. Changelog v1.1.2

### 🛏️ `/lay`-Position-Fix (Kein Absinken mehr auf MinHeight / Y=-64)
* **Versionierung:** Plugin auf Version `1.1.2` (`+0.0.1` Patch) angehoben.
* **Atomares Spawn-Bundle + Position-Sync (`StoneSitPose.java`):** `teleportNpcPacket` wird nun direkt atomar im Spawn-Bundle nach `metaNpcPacket` (und nach jedem `updateSkin`-EntityData-Paket) sowie als Absicherung alle 20 Ticks gesendet (inkl. `removed`-Guard für verzögerte Tasks). Der liegende Körper kann dadurch bei Lag, Chunk-Loads oder EntityData-Updates nicht mehr unten auf das Fake-Bett (`world.getMinHeight()`) snappen.

---

## Changelog v1.1.3

* **Versionierung:** Patch-Update auf `1.1.3`.
* **Build-Fix:** Die Version in der `plugin.yml` wurde nicht neu erzeugt, daher zeigte `/pl` eine alte Version. `processResources` registriert Version und Beschreibung nun als Task-Inputs.

## Changelog v1.2.0

* **Versionierung:** Minor-Update auf `1.2.0` (`+0.1.0`).
* **`/lay` Kopf-Hitbox (`StoneSitPose.java`):** Der liegende Körper bleibt wie bisher unten auf dem Block. Die unsichtbare Kopf-Hitbox sitzt horizontal am gerenderten Kopfzentrum des liegenden NPCs und in einer Höhe, die per Vanilla-Passenger-Attachment exakt dieselbe Sitzhöhe wie auf den Beinen ergibt; andere Spieler können sich per Rechtsklick auf Beine oder Kopf setzen (Kopf-Sitzen). Die Hitbox verschwindet automatisch, wenn der liegende Spieler aufsteht.
* **`/legsup`:** Bleibt unverändert.

---

## Changelog v1.2.1

### /lay – Auf Kopf & Beine setzen (v1.2.1)
- Man kann sich nun sowohl auf die Beine als auch auf den Kopf eines mit /lay liegenden Spielers setzen (per /sit **und** per Rechtsklick), ohne den liegenden Spieler rauszukicken.
- Visuell bleibt der liegende Spieler exakt unverändert; der fehlerhafte headHitbox-ArmorStand wurde entfernt.

---

## Changelog v1.2.2

### /lay – Rechtsklick auf Beine & Live-Rotation (v1.2.2, Folia 26.2)
- **Rechtsklick auf die Beine (`trySitOnLayingLegs`):** Spieler können sich nun auch per Rechtsklick auf die Beine eines mit `/lay` oder `/legsup` liegenden Spielers setzen (funktioniert auch auf normalen Vollblöcken).
- **Zentriertes Sitzen & Live-Bein-Rotation:** Sowohl auf dem Kopf als auch auf den Beinen wird zentriert hingesetzt (`sitInBlockCenter = true`) und der Sitz-ArmorStand dreht sich beim Umschauen live mit der Blickrichtung mit (`Seat.canRotate`, 100 % Folia-region-lokal), sodass die Beine exakt gerade ausgerichtet werden können.

---

## Changelog v1.3.0

### 🔔 Live GitHub-Release-Update-Benachrichtigung im Chat (Folia 26.2)
* **Versionierung:** Plugin auf Version `1.3.0` (`+0.1.0` Minor) angehoben.
* **Live-Update-Checker (`GitHubUpdateChecker`):**
  * Prüft im laufenden Betrieb alle 5 Minuten über den Folia `AsyncScheduler` mit HTTP-`ETag`/`If-None-Match` (`304 Not Modified`) auf neue GitHub Releases.
  * Informiert alle aktuell online befindlichen Admins (OP oder `stonesit.admin`) sofort per `GlobalRegionScheduler` + `EntityScheduler` mit klickbarer SmallCaps-Nachricht, einheitlichem `»`-Prefix & Hover-URL (1× pro neuer Version, Join-Hinweis bleibt zusätzlich aktiv).

---

## Changelog v1.4.0

### 🐍 Neues Feature: `/crawl` (Kriechen, Folia 26.2)
* **Versionierung:** Plugin auf Version `1.4.0` (`+0.1.0` Minor) angehoben.
* **Kriech-Befehl (`/crawl`, Aliase `/gcrawl`, `/stonecrawl`):**
  * Ermöglicht das Kriechen am Boden (inkl. 1-Block-Tunneln) über clientseitige Fake-Barrier-Blöcke und serverseitigen Swim-Pose-Lock (`CrawlManager`, `CrawlCommand`, `CrawlListener`), 100 % Folia-nativ per `EntityScheduler`.
  * Respektiert Welt-/Regions-/WorldGuard-Regeln, Command-Blacklist, `get-up-sneak` und `get-up-damage`.
  * Neue Permission `stonesit.crawl` (in `stonesit.pose.*` und `stonesit.*` enthalten) sowie PlaceholderAPI-Support (`%stonesit_crawling%` und `%stonesit_pose%` → `crawl`).

---

## Changelog v1.4.1

### 🛡️ Sicherheits- & Folia-Thread-Safety-Fixes
* **Versionierung:** Plugin auf Version `1.4.1` (`+0.0.1` Patch) angehoben.
* **Fallschaden-Bypass behoben (`SitListener`):** Vor dem Hinsetzen per Block-Klick, Lay-Bein-Klick, Lay-Spieler-Klick und PlayerSit wird nun geprüft, dass der Spieler am Boden steht (`isOnGround() && fallDistance < 1.5f`).
* **Wand-Clipping behoben (`SitListener.trySitOnLayingPlayer`):** Prüft nun Weltgleichheit, Maximaldistanz (`<= 4.5` Blöcke) und Sichtlinie (`hasLineOfSight`), bevor sich ein Spieler auf einen liegenden Spieler setzen darf.
* **Folia Thread-Safety (`SitManager`, `CrawlManager`):**
  * `checkPoseNightSkip` / `triggerWorldNightSkip`: Spielerstatus (`isValid`, `isSleeping`, `getGameMode`, `getWorld`) wird ausschließlich auf dem jeweiligen `EntityScheduler` abgefragt, während Zeit-/Wetter-Skips sauber auf dem `GlobalRegionScheduler` laufen.
  * `moveSeat`: Passenger-Re-Add nach `teleportAsync` erfolgt erst im `.thenAccept(...)`-Callback auf dem `EntityScheduler` des Seats (mit `internalTeleporting`-Guard).
  * `CrawlManager.restoreBarrier`: Prüft `Bukkit.isOwnedByCurrentRegion(...)` und liest BlockData regionsübergreifend über `Bukkit.getRegionScheduler().execute(...)`.

---

## Changelog v1.4.2

### 🪑 Schnelles Sitz-Wechseln („Teppich-Rutschen") wiederhergestellt (Folia 26.2)
* **Versionierung:** Plugin auf Version `1.4.2` (`+0.0.1` Patch) angehoben.
* **Sitz-Wechsel-Fix (`SitListener.canSitFromCurrentState`):** Spieler, die bereits auf einem Sitz (`Seat`), in einer Pose (`/lay`, `/legsup`, `/spin`) oder auf einem am Boden stehenden/sitzenden PlayerSit-Stapel sitzen, können nun wieder direkt und schnell per Rechtsklick von Block zu Block (z. B. von Teppich zu Teppich / Stufe zu Stufe) sowie auf liegende oder stehende Spieler wechseln – da beim Sitzen auf einem ArmorStand `player.isOnGround()` serverseitig `false` liefert. Der Fallschaden-Bypass-Schutz beim Fallen in der Luft (`!isOnGround() || fallDistance >= 1.5f`) bleibt vollständig aktiv.

---

## Changelog v1.4.3

### 🧢 PlayerSit jederzeit möglich (auch im Flug / in der Luft, Folia 26.2)
* **Versionierung:** Plugin auf Version `1.4.3` (`+0.0.1` Patch) angehoben.
* **Kopf-Sitzen ohne Boden-Zwang (`SitListener.handlePlayerSit`):** Die Boden-/Fallschaden-Prüfung (`canSitFromCurrentState`) wurde aus `handlePlayerSit` entfernt, sodass sich Spieler nun **immer** auf die Köpfe anderer Spieler setzen können – unabhängig davon, ob der sitzende Spieler oder das Ziel gerade fliegt, springt, schwimmt oder in der Luft ist. Der Fallschaden-Bypass-Schutz für Block-Sitzen (`onPlayerInteractBlock`) und liegende Spieler bleibt unverändert aktiv.
