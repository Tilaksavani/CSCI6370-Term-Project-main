
document.addEventListener('DOMContentLoaded', function () {
    var submittables = document.getElementsByClassName('submittable');
    for (var el of submittables) {
        el.addEventListener('keydown', function (e) {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                this.form.submit();
            }
        });
    }
});
