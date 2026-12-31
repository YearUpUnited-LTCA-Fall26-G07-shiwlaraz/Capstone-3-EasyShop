let productService;

class ProductService {

    searchId = 0;


    filter = {
        cat: undefined,
        minPrice: undefined,
        maxPrice: undefined,
        subCategory: undefined,
        queryString: () => {
            let qs = "";
            if(this.filter.cat){ qs = `cat=${this.filter.cat}`; }
            if(this.filter.minPrice)
            {
                const minP = `minPrice=${this.filter.minPrice}`;
                if(qs.length>0) {   qs += `&${minP}`; }
                else { qs = minP; }
            }
            if(this.filter.maxPrice)
            {
                const maxP = `maxPrice=${this.filter.maxPrice}`;
                if(qs.length>0) {   qs += `&${maxP}`; }
                else { qs = maxP; }
            }
            if(this.filter.subCategory)
            {
                const sub = `subCategory=${this.filter.subCategory}`;
                if(qs.length>0) {   qs += `&${sub}`; }
                else { qs = sub; }
            }

            return qs.length > 0 ? `?${qs}` : "";
        }
    }

    addCategoryFilter(cat)
    {
        if(cat == 0) this.clearCategoryFilter();
        else this.filter.cat = cat;
    }
    addMinPriceFilter(price)
    {
        if(price == 0 || price == "") this.clearMinPriceFilter();
        else this.filter.minPrice = price;
    }
    addMaxPriceFilter(price)
    {
        if(price == 0 || price == "") this.clearMaxPriceFilter();
        else this.filter.maxPrice = price;
    }
    addSubcategoryFilter(subCategory)
    {
        if(subCategory == "") this.clearSubcategoryFilter();
        else this.filter.subCategory = subCategory;
    }

    clearCategoryFilter()
    {
        this.filter.cat = undefined;
    }
    clearMinPriceFilter()
    {
        this.filter.minPrice = undefined;
    }
    clearMaxPriceFilter()
    {
        this.filter.maxPrice = undefined;
    }
    clearSubcategoryFilter()
    {
        this.filter.subCategory = undefined;
    }

    async search() {
        const content = document.querySelector("main > .content");
        if (!content) return;
        const id = ++this.searchId;
        content.innerHTML = '<p class="catalog-status">Loading products…</p>';
        try {
            const [response, card] = await Promise.all([
                axios.get(`${config.baseUrl}/products${this.filter.queryString()}`, { timeout: 10000 }),
                axios.get("templates/product.html?v=2")
            ]);
            if (id !== this.searchId || !content.isConnected) return;
            if (!Array.isArray(response.data)) throw new Error("Invalid product list");
            if (!response.data.length) {
                content.innerHTML = '<p class="catalog-status">No products match these filters.</p>';
                return;
            }
            const template = document.createElement("template");
            template.innerHTML = card.data.trim();
            const cards = response.data.map(product => {
                const node = template.content.firstElementChild.cloneNode(true);
                node.querySelector("h4").textContent = product.name;
                node.querySelector(".price").textContent = cartService.currency.format(product.price);
                node.querySelector("p").textContent = product.description || "";
                const image = node.querySelector("img");
                image.alt = product.name;
                image.onerror = () => { image.onerror = null; image.src = "./images/products/no-image.jpg"; };
                image.src = "./images/products/" + encodeURIComponent(product.imageUrl || "no-image.jpg");
                image.onclick = () => showImageDetailForm(product.name, image.src);
                const button = node.querySelector(".buy-product");
                button.onclick = async () => {
                    if (!userService.isLoggedIn()) return showLoginForm();
                    button.disabled = true;
                    button.textContent = "Adding…";
                    try {
                        const added = await cartService.addToCart(product.productId);
                        if (added) {
                            templateBuilder.append("message", {message: "Added to cart. Select View Cart to check out."}, "errors");
                        }
                    } finally {
                        button.disabled = false;
                        button.textContent = "Add to Cart";
                    }
                };
                return node;
            });
            content.replaceChildren(...cards);
        } catch (error) {
            if (id !== this.searchId || !content.isConnected) return;
            content.innerHTML = '<p class="catalog-status">Cannot load products. Check that Spring Boot is running on port 8080, then click Home to retry.</p>';
        }
    }
}

document.addEventListener("DOMContentLoaded", () => {
    productService = new ProductService();
});
