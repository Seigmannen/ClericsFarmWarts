# Cleric Wart Farming

> **⚠️ BETA**
> This is a beta release. Expect bugs, and back up your worlds before using it.
> Dette er en beta. Regn med feil, og ta backup av verdenene dine før du bruker den.

[English](#english) · [Norsk](#norsk)

## English

A Fabric mod for Minecraft 26.3 that lets clerics farm nether wart, inspired by the `clericsFarmWarts` rule from [Carpet Extra](https://github.com/gnembon/carpet-extra). Always on, no Carpet needed.

### What it does

- Clerics harvest mature nether wart on soul sand
- Clerics replant nether wart on empty soul sand
- Clerics pick up nether wart from the ground
- Farmers and other villagers work as in vanilla. Farmers never plant nether wart on farmland.

### Building a farm

1. Place a **brewing stand** (the cleric's job site) and a **bed**.
2. Place **soul sand** within about 4 blocks of where the cleric works, with air above it.
3. Give the cleric a few **nether wart** by throwing it on the ground nearby.
4. The cleric harvests and replants during work hours (daytime). It keeps the wart it picks up; once its inventory is full, harvested wart stays on the ground and can be collected with hoppers or a hopper minecart under the farm.

The `mobGriefing` game rule (`mob_griefing`) must be on, as for farmer farms.

### Requirements

Minecraft 26.3, Fabric Loader 0.19.5+, Fabric API, Java 25. The mod only changes server logic, so on a server only the server needs it.

## Norsk

En Fabric-mod for Minecraft 26.3 som lar clerics dyrke nether wart, inspirert av regelen `clericsFarmWarts` fra [Carpet Extra](https://github.com/gnembon/carpet-extra). Alltid på, Carpet trengs ikke.

### Hva den gjør

- Clerics høster moden nether wart på soul sand
- Clerics planter ny nether wart på tom soul sand
- Clerics plukker opp nether wart fra bakken
- Bønder og andre villagers fungerer som i vanilla. Bønder planter aldri nether wart på farmland.

### Slik bygger du en farm

1. Sett ut en **brewing stand** (arbeidsstedet til clericen) og en **seng**.
2. Legg **soul sand** innenfor ca. 4 blokker fra der clericen jobber, med luft over.
3. Gi clericen noen **nether wart** ved å kaste dem på bakken i nærheten.
4. Clericen høster og planter i arbeidstiden (på dagtid). Den beholder warten den plukker opp; når inventaret er fullt, blir høstet wart liggende på bakken og kan samles med hoppere eller en hopper-minecart under farmen.

Spillregelen `mob_griefing` må være på, akkurat som for bondefarmer.

### Krav

Minecraft 26.3, Fabric Loader 0.19.5+, Fabric API, Java 25. Moden endrer bare serverlogikk, så på en server trenger bare serveren den.

## Building / Bygging

- `gradlew build` → `build/libs/clericwarts-<version>.jar`
- `gradlew runGameTest` runs the automatic in-game tests / kjører de automatiske testene

## License / Lisens

MIT. Inspired by Carpet Extra by gnembon.
