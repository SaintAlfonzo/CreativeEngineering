// Food values of vanilla items (Creative Delight startup script in the jar; restart to apply). Rows of global.foodValueCopies,
// applied by creativedelight/food_value_copies.js.
global.foodValueCopies = global.foodValueCopies || {}

// Fermented spider eyes can be eaten: a spider eye's hunger and saturation (2, 3.2), no poison (ingredients #45)
global.foodValueCopies.fermented_spider_eye = { from: 'spider_eye', effects: false }
