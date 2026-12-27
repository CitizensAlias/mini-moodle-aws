function initMaterialTypeToggle() {
    document.querySelectorAll("[data-material-form]").forEach(function (form) {
        var select = form.querySelector("[data-material-type-select]");
        var textGroup = form.querySelector("[data-text-content-group]");
        var imageGroup = form.querySelector("[data-image-upload-group]");

        function updateVisibility() {
            var isImage = select.value === "Image";
            textGroup.classList.toggle("ssr-hidden", isImage);
            imageGroup.classList.toggle("ssr-hidden", !isImage);
        }

        select.onchange = updateVisibility;
        updateVisibility();
    });
}

initMaterialTypeToggle();
if (window.Blazor) {
    window.Blazor.addEventListener("enhancedload", initMaterialTypeToggle);
}
