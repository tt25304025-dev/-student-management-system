document.addEventListener("DOMContentLoaded", function () {
    var toggleBtn = document.getElementById("sidebarToggle");
    var sidebar = document.getElementById("appSidebar");
    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener("click", function () {
            sidebar.classList.toggle("show");
        });
    }

    var deleteModal = document.getElementById("deleteConfirmModal");
    if (deleteModal) {
        deleteModal.addEventListener("show.bs.modal", function (event) {
            var button = event.relatedTarget;
            var form = document.getElementById("deleteConfirmForm");
            if (button && form) {
                form.action = button.getAttribute("data-action");
                var idInput = form.querySelector("input[name='id']");
                if (idInput) {
                    idInput.value = button.getAttribute("data-id");
                }
            }
        });
    }
});
