function selectAllCheckboxes(form)
{
  for (var i=0;i<form.elements.length;i++)
  {
    var element = form.elements[i];

    if (element.type == 'checkbox')
    {
      element.checked = form.elements['selectAllCheckbox'].checked;
    }
  }
}

function showElement(element)
{
  value = document.getElementById(element).style.display;

  if (value == "none")
  {
    value = "block";
  }
  else
  {
    value = "none";
  }

  document.getElementById(element).style.display = value;
}