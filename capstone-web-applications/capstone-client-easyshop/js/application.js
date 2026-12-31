let afterLogin = null;

function openAccountPage(page) {
    if (userService.isLoggedIn()) return page();
    afterLogin = page;
    showLoginForm();
}


function showLoginForm(registeredName = '') {
    templateBuilder.build('login-form', {}, 'login', () => {
        if (registeredName) {
            document.getElementById('username').value = registeredName;
            document.getElementById('registered').hidden = false;
            document.getElementById('password').focus();
        } else {
            document.getElementById('username').focus();
        }
    });
}

function showSignup() {
    templateBuilder.build('register-form', {}, 'login', () => {
        document.getElementById('signup-name').focus();
    });
}

async function submitSignup(form) {
    const username = form.elements.accountName.value.trim();
    const password = form.elements.newPassword.value;
    const confirm = form.elements.confirmPassword.value;
    const message = form.querySelector('[role="alert"]');
    const submit = form.querySelector('[type="submit"]');
    if (submit.disabled) return;
    if (!username || !password.trim()) {
        message.textContent = 'Enter a username and password.';
        return;
    }
    if (password !== confirm) {
        message.textContent = 'Passwords do not match. Please confirm your password again.';
        return;
    }
    message.textContent = '';
    submit.disabled = true;
    submit.textContent = 'Creating account…';
    try {
        await userService.register(username, password, confirm);
        if (form.isConnected) showLoginForm(username);
    } catch (error) {
        if (!form.isConnected) return;
        const status = error.response?.status;
        if (status === 409 || /already exists/i.test(error.response?.data?.message || '')) {
            message.textContent = 'That username is taken. Try another or log in.';
        } else if (status === 400) {
            message.textContent = 'Check your details or try another username.';
        } else {
            message.textContent = 'Could not confirm registration. Check the API and try logging in.';
        }
        submit.disabled = false;
        submit.textContent = 'Create account';
    }
}

function hideModalForm()
{
    afterLogin = null;
    templateBuilder.clear('login');
}

function login()
{
    const username = document.getElementById("username").value;
    const password = document.getElementById("password").value;

    userService.login(username, password, afterLogin);
    hideModalForm()
}

function showImageDetailForm(product, imageUrl)
{
    const imageDetail = {
        name: product,
        imageUrl: imageUrl
    };

    templateBuilder.build('image-detail',imageDetail,'login')
}

function loadHome()
{
    templateBuilder.build("home", {}, "main", () => {
        productService.search();
        categoryService.getAllCategories(loadCategories);
    });
}

function editProfile()
{
    profileService.loadProfile();
}

function saveProfile()
{
    const firstName = document.getElementById("firstName").value;
    const lastName = document.getElementById("lastName").value;
    const phone = document.getElementById("phone").value;
    const email = document.getElementById("email").value;
    const address = document.getElementById("address").value;
    const city = document.getElementById("city").value;
    const state = document.getElementById("state").value;
    const zip = document.getElementById("zip").value;

    const profile = {
        firstName,
        lastName,
        phone,
        email,
        address,
        city,
        state,
        zip
    };

    profileService.updateProfile(profile);
}

function showCart()
{
    cartService.loadCartPage();
}

function clearCart()
{
    cartService.clearCart();
}

function setCategory(control)
{
    productService.addCategoryFilter(control.value);
    productService.search();

}

function setSubcategory(control)
{
    productService.addSubcategoryFilter(control.value);
    productService.search();

}

function setMinPrice(control)
{
    // const slider = document.getElementById("min-price");
    const label = document.getElementById("min-price-display")
    label.innerText = control.value;

    const value = control.value != 0 ? control.value : "";
    productService.addMinPriceFilter(value)
    productService.search();

}

function setMaxPrice(control)
{
    // const slider = document.getElementById("min-price");
    const label = document.getElementById("max-price-display")
    label.innerText = control.value;

    const value = control.value != 1500 ? control.value : "";
    productService.addMaxPriceFilter(value)
    productService.search();

}

function closeError(control)
{
    setTimeout(() => {
        control.click();
    },3000);
}

document.addEventListener('DOMContentLoaded', () => {

    loadHome();
});
