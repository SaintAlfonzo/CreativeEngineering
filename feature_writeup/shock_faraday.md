<!-- Player page draft for the CurseForge project page (project_pages/page_format.md). Describes planned features
(plan_shocked_electrified.md, effects #29 to #31, electrified-blocks); publish only after they are built and
re-checked. CurseForge needs the image uploaded and its link replaced. -->

***

## <u><strong>Electricity and Faraday gear</strong></u>

Electric shocks, the gear that stops them, and metal builds that carry power.

### Shocked effect

<div class="spoiler"><ul>
<li><strong>Level I (low voltage):</strong> no walking or crouching, slight zoom.</li>
<li><strong>Level II (medium voltage):</strong> also no looking around or switching items, stronger zoom.</li>
<li><strong>Level III (high voltage and lightning):</strong> also no item use, an open inventory closes, strongest zoom.</li>
<li><strong>Still allowed:</strong> jumping, chat and opening the inventory; items cannot be moved.</li>
<li><strong>In the air:</strong> acts one level lower; there is no cure.</li>
<li><strong>Contact:</strong> bumping a shocked player or mob pushes you back a little; level III passes on level II for 2 seconds, level II passes on level I for 1 second, with a 1 second cooldown; a target already shocked as strongly gains nothing.</li>
<li><strong>Mobs:</strong> no walking at I, no head turning at II, no attacking at III.</li>
<li><strong>Sources:</strong> lightning, revolver with Amplifier Electron Tubes, live wires (Immersive Engineering, Create: Power Grid), Tesla coil, electrified blocks.</li>
<li><strong>Random item use (server option, off):</strong> shocked players use and attack at random, never breaking or placing a block.</li>
</ul></div>

### Faraday gear

<div class="spoiler"><ul>
<li><strong>Full armor set (Immersive Engineering):</strong> blocks every electric source.</li>
<li><strong>Faraday Gloves:</strong> worn in the Curios hands slot; mine and use live blocks safely.</li>
<li><strong>Chestplate:</strong> crafted with 2 gloves, shows them when worn and works like them.</li>
<li><strong>Armor values:</strong> iron protection (2, 6, 5, 2), enchantability 5.</li>
<li><strong>Recycling:</strong> the glove and each armor piece smelt into 1 aluminum ingot.</li>
<li><strong>Recipes:</strong> aluminum plates, rubber, ersatz leather and leather armor.<br><img src="shock_faraday/faraday_recipes.png" alt="Faraday Glove and armor crafting recipes"></li>
</ul></div>

### Electrified blocks

<div class="spoiler"><ul>
<li><strong>Electrified rows:</strong> metal blocks in a straight line between two connectors of one voltage, hammered into the end blocks.</li>
<li><strong>Touch:</strong> sparks, damage and a push from the sides and bottom; Shocked on top. Mining or using a live block counts as touching it.</li>
<li><strong>Power use:</strong> every shocked player or mob draws energy from the source, more at higher voltage (configurable).</li>
<li><strong>Length:</strong> one metal per row, any shapes; copper, gold, electrum and aluminum reach 32 blocks, other metals 16.</li>
<li><strong>Taking apart:</strong> breaking a row block or unhammering a connector frees both connectors; mining a connector's support block drops that connector.</li>
<li><strong>Information:</strong> What The Hell Is That shows conductivity, maximum distance, voltage and circuit state; Just Enough Items has an electrification page.</li>
<li><strong>Doors, trapdoors and gates:</strong> open or close the circuit.</li>
<li><strong>Pylons:</strong> low, medium and high voltage pillars, up to 8 blocks each, that power the rows on their faces; rubber insulates single faces.</li>
<li><strong>Insulated metal blocks:</strong> crafted with rubber; never conduct.</li>
</ul></div>
