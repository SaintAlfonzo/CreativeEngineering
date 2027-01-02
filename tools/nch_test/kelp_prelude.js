// Stubs for tools/nch_test/kelp_test.js: real Gson through Java.loadClass, and the server events the kelp script uses.
Java = { loadClass: function (n) { return n === 'com.google.gson.JsonParser' ? __JsonParser : {} } };
console.warn = function (m) { __errors.push(String(m)) };
var __handlers = {};
var ServerEvents = { recipes: function (f) { __handlers.recipes = f }, tags: function (type, f) { __handlers[type] = f } };
