/* ============================================================
   页面交互：字数统计、快速填充示例、防重复提交
   ============================================================ */
(function () {
    "use strict";

    var content = document.getElementById("content");
    var charCount = document.getElementById("charCount");
    var form = document.getElementById("qrForm");
    var submitBtn = document.getElementById("submitBtn");

    if (!content || !form) {
        return;
    }

    var MAX_LENGTH = 1000;

    function refreshCounter() {
        if (!charCount) {
            return;
        }
        var length = content.value.length;
        charCount.textContent = String(length);
        var counter = charCount.parentNode;
        if (counter) {
            counter.classList.toggle("over", length > MAX_LENGTH);
        }
    }

    // 输入时实时统计字数
    content.addEventListener("input", refreshCounter);
    refreshCounter();

    // 快速填充示例内容
    var chips = document.querySelectorAll(".chip");
    Array.prototype.forEach.call(chips, function (chip) {
        chip.addEventListener("click", function () {
            content.value = chip.getAttribute("data-value") || "";
            refreshCounter();
            content.focus();
        });
    });

    // 提交时禁用按钮，避免用户重复点击生成多张图片
    form.addEventListener("submit", function () {
        if (content.value.trim() === "") {
            content.focus();
            return;
        }
        if (submitBtn) {
            submitBtn.disabled = true;
            submitBtn.textContent = "正在生成…";
        }
    });
})();
