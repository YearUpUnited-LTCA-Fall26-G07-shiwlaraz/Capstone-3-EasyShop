let templateBuilder = {};

class TemplateBuilder
{
    build(templateName, value, target, callback)
    {
        axios.get(`templates/${templateName}.html?v=4`)
            .then(response => {
                try
                {
                    const template = response.data;
                    const html = Mustache.render(template, value);
                    const container = document.getElementById(target);
                    if (!container) return;
                    container.innerHTML = html;

                    if(callback) callback();
                }
                catch(e)
                {
                    console.log(e);
                }
            })
    }

    clear(target)
    {
        document.getElementById(target).innerHTML = "";
    }

    append(templateName, value, target)
    {
        axios.get(`templates/${templateName}.html?v=4`)
             .then(response => {
                 try
                 {
                     const template = response.data;
                     const html = Mustache.render(template, value);

                     const element = this.createElementFromHTML(html);
                     const parent = document.getElementById(target);
                     parent.appendChild(element);

                     if(target == "errors")
                     {
                         setTimeout(() => {
                             element.remove();
                         }, 3000);
                     }
                 }
                 catch(e)
                 {
                     console.log(e);
                 }
             })
    }

    createElementFromHTML(htmlString)
    {
        const div = document.createElement('div');
        div.innerHTML = htmlString.trim();

        // Change this to div.childNodes to support multiple top-level nodes.
        return div.firstChild;
    }

}

document.addEventListener('DOMContentLoaded', () => {
    templateBuilder = new TemplateBuilder();
});
