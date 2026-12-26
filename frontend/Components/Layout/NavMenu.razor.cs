using Microsoft.AspNetCore.Components;

namespace minimoodle.Components.Layout
{
    public partial class NavMenu
    {
        [Inject]
        private NavigationManager NavigationManager { get; set; } = null!;

        private string GetNavClass(string href, bool exact = false)
        {
            var currentUri = NavigationManager.ToBaseRelativePath(NavigationManager.Uri);
            var queryIndex = currentUri.IndexOf('?');
            if (queryIndex >= 0)
            {
                currentUri = currentUri[..queryIndex];
            }
            currentUri = currentUri.Trim('/');

            var isActive = exact
                ? string.IsNullOrEmpty(currentUri)
                : currentUri.Equals(href, StringComparison.OrdinalIgnoreCase)
                || currentUri.StartsWith($"{href}/", StringComparison.OrdinalIgnoreCase);

            return isActive ? "top-nav-btn top-nav-btn-active text-nowrap" : "top-nav-btn text-nowrap";
        }
    }
}
