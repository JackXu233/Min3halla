function isTakingDrink(ctx) {
    return ctx.baseAction === "RELOAD_EMPTY";
}

function hasDrink(ctx) {
    return ctx.ammo > 0;
}
