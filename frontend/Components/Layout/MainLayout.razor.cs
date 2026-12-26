using MudBlazor;

namespace minimoodle.Components.Layout
{
    public partial class MainLayout
    {
        private MudTheme _theme = new();

        protected override void OnInitialized()
        {
            _theme = new MudTheme
            {
                PaletteLight = new PaletteLight
                {
                    Primary = "#1E4E79",
                    PrimaryDarken = "#163A5B",
                    PrimaryLighten = "#2C6AA0",
                    Secondary = "#2A9D8F",
                    SecondaryDarken = "#218074",
                    SecondaryLighten = "#46B3A6",
                    Background = "#F5F7FA",
                    BackgroundGray = "#EEF2F6",
                    Surface = "#FFFFFF",
                    AppbarBackground = "#1E4E79",
                    AppbarText = "#FFFFFF",
                    TextPrimary = "#1F2937",
                    TextSecondary = "#6B7280",
                    TextDisabled = "#9CA3AF",
                    ActionDefault = "#4B5563",
                    LinesDefault = "#E5E7EB",
                    TableLines = "#E5E7EB",
                    Divider = "#E5E7EB",
                    Success = "#16A34A",
                    Warning = "#D97706",
                    Error = "#DC2626",
                    Info = "#2563EB",
                    GrayLight = "#E5E7EB",
                    GrayLighter = "#F3F4F6"
                },
                LayoutProperties = new LayoutProperties
                {
                    AppbarHeight = "64px",
                    DefaultBorderRadius = "8px"
                }
            };
        }
    }
}
