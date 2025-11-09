package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage extends BaseTest
{
    public LoginPage(WebDriver driver)
    {
        super(driver);
    }

    //1. Identify webelements
    private By userNameField = By.xpath("//input[@name='username']");
    private By passwordField = By.xpath("//input[@name='password' and @type='password']");
    private By loginButton = By.xpath("//button[contains(.,'Login')]");
    private By errorText = By.xpath("//p[contains(.,'Invalid credentials')]");
    //4. Actions

    public void enterUserName(String username)
    {
        enterValue(userNameField,username);
    }

    public void enterPassword(String password)
    {
        enterValue(passwordField,password);
    }

    public void clickingLogin()
    {
        click(loginButton);
    }

    public String getErrorText()
    {
        return getText(errorText);
    }

}

