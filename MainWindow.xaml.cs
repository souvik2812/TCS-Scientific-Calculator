using System;
using System.IO;
using System.Linq;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Input;
using System.Windows.Media.Imaging;
using Microsoft.Win32;
using ScientificCalculator.Engine;

namespace ScientificCalculator;

public partial class MainWindow : Window
{
    private readonly CalculatorEngine _engine = new();
    private BitmapImage? _spriteSheet;
    private CroppedBitmap? _helpNormal;
    private CroppedBitmap? _helpHover;
    private CroppedBitmap? _backNormal;
    private CroppedBitmap? _backHover;
    private CroppedBitmap? _closeIcon;

    private bool _isHelpVisible;

    public MainWindow()
    {
        InitializeComponent();
        LoadSprites();
        ConfigureAlwaysOnTopFeature();
        SyncDisplay();
    }

    private void ConfigureAlwaysOnTopFeature()
    {
        bool alwaysOnTop;
        string[] args = Environment.GetCommandLineArgs();
        if (args.Contains("--always-on-top", StringComparer.OrdinalIgnoreCase))
        {
            alwaysOnTop = true;
        }
        else if (args.Contains("--normal", StringComparer.OrdinalIgnoreCase))
        {
            alwaysOnTop = false;
        }
        else
        {
#if ALWAYS_ON_TOP
            alwaysOnTop = true;
#else
            alwaysOnTop = false;
#endif
            try
            {
                using RegistryKey? key = Registry.CurrentUser.OpenSubKey(@"Software\TCSScientificCalculator");
                if (key?.GetValue("InstallDir") is string installDir && !string.IsNullOrWhiteSpace(installDir))
                {
                    string exeDir = Path.GetFullPath(AppContext.BaseDirectory).TrimEnd(Path.DirectorySeparatorChar);
                    string regDir = Path.GetFullPath(installDir).TrimEnd(Path.DirectorySeparatorChar);
                    if (string.Equals(exeDir, regDir, StringComparison.OrdinalIgnoreCase) &&
                        key.GetValue("AlwaysOnTopFeature") is int featureFlag)
                    {
                        alwaysOnTop = featureFlag == 1;
                    }
                }
            }
            catch
            {
                // Fallback cleanly to compile-time default
            }
        }

        Topmost = alwaysOnTop;
    }

    private void LoadSprites()
    {
        _spriteSheet = new BitmapImage(new Uri("pack://application:,,,/Assets/Sprite.png", UriKind.Absolute));
        _helpNormal = new CroppedBitmap(_spriteSheet, new Int32Rect(22, 8, 54, 25));
        _helpHover = new CroppedBitmap(_spriteSheet, new Int32Rect(82, 8, 54, 25));
        _backNormal = new CroppedBitmap(_spriteSheet, new Int32Rect(22, 43, 54, 25));
        _backHover = new CroppedBitmap(_spriteSheet, new Int32Rect(82, 43, 54, 25));
        _closeIcon = new CroppedBitmap(_spriteSheet, new Int32Rect(204, 13, 16, 16));

        HelpBtnImage.Source = _helpNormal;
        CloseBtnImage.Source = _closeIcon;
    }

    private void SyncDisplay()
    {
        DisplayBox.Text = _engine.Display;
        HistoryBox.Text = _engine.History;
        MemoryIndicator.Visibility = _engine.HasMemory ? Visibility.Visible : Visibility.Collapsed;
    }

    private void HeaderBar_MouseLeftButtonDown(object sender, MouseButtonEventArgs e)
    {
        if (e.ButtonState == MouseButtonState.Pressed)
        {
            DragMove();
        }
    }

    private void CloseBtn_Click(object sender, RoutedEventArgs e)
    {
        Close();
    }

    private void MinMaxBtn_Click(object sender, RoutedEventArgs e)
    {
        WindowState = WindowState.Minimized;
    }

    private void HelpBtn_Click(object sender, RoutedEventArgs e)
    {
        _isHelpVisible = !_isHelpVisible;
        CalculatorView.Visibility = _isHelpVisible ? Visibility.Collapsed : Visibility.Visible;
        HelpView.Visibility = _isHelpVisible ? Visibility.Visible : Visibility.Collapsed;
        HelpBtnImage.Source = _isHelpVisible ? _backNormal : _helpNormal;
    }

    private void HelpBtn_MouseEnter(object sender, MouseEventArgs e)
    {
        HelpBtnImage.Source = _isHelpVisible ? _backHover : _helpHover;
    }

    private void HelpBtn_MouseLeave(object sender, MouseEventArgs e)
    {
        HelpBtnImage.Source = _isHelpVisible ? _backNormal : _helpNormal;
    }

    private void ModeRadio_Checked(object sender, RoutedEventArgs e)
    {
        if (sender is RadioButton rb && rb.Content is string modeText)
        {
            _engine.SetMode(modeText == "Rad" ? "rad" : "deg");
        }
    }

    private void DigitBtn_Click(object sender, RoutedEventArgs e)
    {
        if (sender is Button { Tag: string tag })
        {
            _engine.PressDigit(tag);
            SyncDisplay();
        }
    }

    private void ConstBtn_Click(object sender, RoutedEventArgs e)
    {
        if (sender is Button { Tag: string tag })
        {
            _engine.PressConstant(tag);
            SyncDisplay();
        }
    }

    private void BinaryBtn_Click(object sender, RoutedEventArgs e)
    {
        if (sender is Button { Tag: string rawTag })
        {
            string tag = rawTag.StartsWith("bin:", StringComparison.Ordinal) ? rawTag[4..] : rawTag;
            _engine.PressBinaryOp(tag);
            SyncDisplay();
        }
    }

    private void UnaryBtn_Click(object sender, RoutedEventArgs e)
    {
        if (sender is Button { Tag: string tag })
        {
            _engine.PressUnaryOp(tag);
            SyncDisplay();
        }
    }

    private void MemoryBtn_Click(object sender, RoutedEventArgs e)
    {
        if (sender is Button { Tag: string tag })
        {
            _engine.PressMemory(tag);
            SyncDisplay();
        }
    }

    private void CommandBtn_Click(object sender, RoutedEventArgs e)
    {
        if (sender is Button { Tag: string tag })
        {
            _engine.PressCommand(tag);
            SyncDisplay();
        }
    }
}
