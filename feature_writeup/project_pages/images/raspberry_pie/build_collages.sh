#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# Builds the Raspberry Pie project page images from the 1920x1080 screenshots in shots/:
# crops each shot to its book or panel, then joins them into strips and grids. Needs ImageMagick.
# Run from anywhere: bash build_collages.sh
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
SRC=$HERE/shots
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
BG='#1b1b1b'
crop() { convert "$SRC/$1.png" -crop "$2" +repage "$TMP/$1.png"; }
PANEL=1160x668+380+204; BOOK=830x760+548+138; CAR=470x540+722+252; CART=950x540+722+252
for f in 0_diet_bonus 2_diet_bonus 6_diet_bonus 6_diet_bonus_filled 6_slot_pick 22_diet_bonus_filled 50_diet_bonus \
	50_diet_bonus_change 50_diet_bonus_swapped 50_slot_swap 50_slot_food_loss; do crop $f $PANEL; done
for f in jump_boost_1 jump_boost_2 jump_boost_3; do crop $f 600x470+380+204; done
for f in 0_diet_ladder 2_diet_ladder 6_diet_ladder 22_diet_ladder 50_diet_ladder 6_milestones 22_milestones \
	50_milestones 0_overview 2_overview good_meal; do crop $f $BOOK; done
crop 6_overview 930x760+548+138; crop diversity_detail 940x760+548+138; crop 22_overview 1250x760+548+138
crop 22_diet_ladder 830x900+548+138; mv "$TMP/22_diet_ladder.png" "$TMP/22_diet_ladder_btn.png"; crop 22_diet_ladder $BOOK
crop carrot_overview $CAR
for f in carrot_diversity carrot_hunger carrot_latest carrot_newest carrot_saturation; do crop $f $CART; done
crop diversity_tooltip 720x700+660+180
cd "$TMP"
row() { local h=$1 out=$2; shift 2; montage "$@" -background "$BG" -tile x1 -geometry x${h}+5+5 "$HERE/$out"; }
grid() { local t=$1 h=$2 out=$3; shift 3; montage "$@" -background "$BG" -tile $t -geometry x${h}+5+5 "$HERE/$out"; }
row 420 rp_hero.png 22_diet_ladder_btn.png 22_diet_bonus_filled.png
row 380 rp_tooltip.png diversity_tooltip.png 22_overview.png
row 330 rp_ladder_climb.png 0_diet_ladder.png 2_diet_ladder.png 6_diet_ladder.png 22_diet_ladder.png 50_diet_ladder.png
row 380 rp_milestones.png 6_milestones.png 22_milestones.png 50_milestones.png
row 380 rp_meals.png 0_overview.png 6_overview.png good_meal.png
row 380 rp_meal_hover.png 2_overview.png diversity_detail.png
row 330 rp_slot_fill.png 6_diet_bonus.png 6_slot_pick.png 6_diet_bonus_filled.png
grid 2x2 330 rp_slots_by_diversity.png 0_diet_bonus.png 2_diet_bonus.png 22_diet_bonus_filled.png 50_diet_bonus.png
row 300 rp_levels.png jump_boost_1.png jump_boost_2.png jump_boost_3.png
grid 2x2 330 rp_change.png 50_diet_bonus_change.png 50_slot_swap.png 50_slot_food_loss.png 50_diet_bonus_swapped.png
grid 3x 300 rp_dictionary_sort.png carrot_newest.png carrot_latest.png carrot_hunger.png carrot_saturation.png carrot_diversity.png
row 380 rp_dictionary_overview.png carrot_overview.png
